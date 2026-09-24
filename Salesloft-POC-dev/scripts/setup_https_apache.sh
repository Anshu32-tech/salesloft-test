#!/bin/bash
# ==============================================================================
# setup_https_apache.sh
#
# Fetches the TLS certificate + private key from AWS Secrets Manager and
# configures Apache to serve HTTPS on :443, with :80 redirecting to :443.
# Idempotent -- safe to re-run on every deploy. Only rewrites files and
# restarts Apache if the secret's content actually changed, so routine
# redeploys don't cause unnecessary downtime, but rotating the secret and
# redeploying (or re-running this script manually) picks up the new cert
# automatically.
#
# The cert/key themselves NEVER touch the repo, git history, or the S3
# deployment bundle -- only this script (which contains no secret material)
# does. This supersedes setup_apache_proxy.sh's plain-HTTP-only vhost once
# it's run; run setup_apache_proxy.sh first for initial HTTP bring-up if
# needed, then this script takes over the same vhost file.
#
# PREREQUISITES (one-time, manual):
#   1. Store the cert in Secrets Manager as a single JSON secret with this
#      exact shape:
#        {
#          "certificate": "-----BEGIN CERTIFICATE-----\n...\n-----END CERTIFICATE-----",
#          "private_key": "-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----",
#          "chain": "-----BEGIN CERTIFICATE-----\n...\n-----END CERTIFICATE-----"
#        }
#      "chain" (intermediate/CA cert) is optional -- omit the key entirely
#      if your cert is provided as a single leaf cert with no separate chain.
#   2. Attach an IAM policy to the EC2 instance's role granting
#      secretsmanager:GetSecretValue scoped to that specific secret's ARN.
#   3. Set SSL_SECRET_NAME (and SERVER_DOMAIN) in /home/ubuntu/app/.env --
#      see defaults below.
# ==============================================================================

set -e
log() { echo "[setup_https_apache] $1"; }

# Source .env directly rather than relying on the caller's shell having
# already exported these values -- this makes the script self-contained
# whether it's invoked manually (sudo bash scripts/setup_https_apache.sh)
# or via prepare.sh during a CodeDeploy run. sudo strips inherited
# environment variables by default (even ones you exported yourself before
# calling sudo, unless using sudo -E), so relying on caller state alone is
# fragile -- sourcing the file directly here avoids that entirely.
ENV_FILE="/home/ubuntu/app/.env"
if [ -f "$ENV_FILE" ]; then
  set -a
  source "$ENV_FILE"
  set +a
else
  echo "ERROR: $ENV_FILE not found -- cannot read SSL_SECRET_NAME/SERVER_DOMAIN." >&2
  exit 1
fi

SECRET_NAME="${SSL_SECRET_NAME:?Set SSL_SECRET_NAME in .env to the Secrets Manager secret name/ARN}"
SERVER_DOMAIN="${SERVER_DOMAIN:?Set SERVER_DOMAIN in .env to the domain this cert covers}"
AWS_REGION="${AWS_REGION:-eu-north-1}"
PROXY_PORT="${APP_PROXY_PORT:-8081}"
CERT_DIR="/etc/ssl/salesloft"

# ---- Detect OS family (same pattern as setup_apache_proxy.sh) --------------
if [ -f /etc/os-release ]; then
  . /etc/os-release
  OS_ID="$ID"
else
  echo "ERROR: cannot detect OS (missing /etc/os-release)" >&2
  exit 1
fi

case "$OS_ID" in
  amzn|rhel|centos|fedora)
    PKG_FAMILY="rpm"
    APACHE_SVC="httpd"
    VHOST_DIR="/etc/httpd/conf.d"
    LOG_DIR="/var/log/httpd"
    ;;
  ubuntu|debian)
    PKG_FAMILY="deb"
    APACHE_SVC="apache2"
    VHOST_DIR="/etc/apache2/sites-available"
    LOG_DIR="/var/log/apache2"
    ;;
  *)
    echo "ERROR: unsupported OS '$OS_ID'" >&2
    exit 1
    ;;
esac

# ---- 1. Ensure jq and mod_ssl are available ---------------------------------
if ! command -v jq &>/dev/null; then
  log "Installing jq..."
  if [ "$PKG_FAMILY" == "rpm" ]; then
    yum install -y jq
  else
    apt-get update -y && apt-get install -y jq
  fi
fi

if [ "$PKG_FAMILY" == "deb" ]; then
  a2enmod ssl >/dev/null 2>&1 || true
else
  for mod_conf in /etc/httpd/conf.modules.d/*.conf; do
    sed -i -e 's/^#\(LoadModule ssl_module .*\)/\1/' "$mod_conf" 2>/dev/null || true
  done
fi

# ---- 2. Fetch the secret ----------------------------------------------------
log "Fetching secret '$SECRET_NAME' from Secrets Manager..."
SECRET_JSON=$(aws secretsmanager get-secret-value \
  --secret-id "$SECRET_NAME" \
  --region "$AWS_REGION" \
  --query 'SecretString' \
  --output text)

NEW_CERT=$(echo "$SECRET_JSON" | jq -r '.certificate')
NEW_KEY=$(echo "$SECRET_JSON" | jq -r '.private_key')
NEW_CHAIN=$(echo "$SECRET_JSON" | jq -r '.chain // empty')

if [ -z "$NEW_CERT" ] || [ "$NEW_CERT" == "null" ] || [ -z "$NEW_KEY" ] || [ "$NEW_KEY" == "null" ]; then
  echo "ERROR: secret '$SECRET_NAME' is missing 'certificate' or 'private_key'." >&2
  echo "Expected JSON shape -- see this script's header comment." >&2
  exit 1
fi

# ---- 3. Write cert/key to disk only if changed (idempotent, minimizes restarts) --
mkdir -p "$CERT_DIR"
chmod 700 "$CERT_DIR"

CERT_FILE="$CERT_DIR/fullchain.pem"
KEY_FILE="$CERT_DIR/privkey.pem"
CHAIN_FILE="$CERT_DIR/chain.pem"

CONTENT_CHANGED=0

write_if_changed() {
  local content="$1" target="$2"
  if [ ! -f "$target" ] || [ "$(cat "$target" 2>/dev/null)" != "$content" ]; then
    echo "$content" > "$target"
    chmod 600 "$target"
    CONTENT_CHANGED=1
  fi
}

write_if_changed "$NEW_CERT" "$CERT_FILE"
write_if_changed "$NEW_KEY" "$KEY_FILE"

if [ -n "$NEW_CHAIN" ]; then
  write_if_changed "$NEW_CHAIN" "$CHAIN_FILE"
  CHAIN_DIRECTIVE="SSLCertificateChainFile ${CHAIN_FILE}"
else
  rm -f "$CHAIN_FILE"
  CHAIN_DIRECTIVE=""
fi

if [ "$CONTENT_CHANGED" -eq 1 ]; then
  log "Certificate/key content changed -- will rewrite vhost and restart Apache."
else
  log "Certificate/key unchanged since last run."
fi

# ---- 4. Write the combined HTTP-redirect + HTTPS vhost ----------------------
VHOST_FILE="$VHOST_DIR/salesloft.conf"
mkdir -p "$LOG_DIR"

log "Writing combined HTTP-redirect + HTTPS VirtualHost to $VHOST_FILE"
cat > "$VHOST_FILE" <<EOF
<VirtualHost *:80>
    ServerName ${SERVER_DOMAIN}

    # Redirect all plain HTTP to HTTPS -- once a real cert is in place,
    # there's no reason to keep serving the app unencrypted.
    RewriteEngine On
    RewriteCond %{HTTPS} off
    RewriteRule ^(.*)$ https://%{HTTP_HOST}%{REQUEST_URI} [L,R=301]
</VirtualHost>

<VirtualHost *:443>
    ServerName ${SERVER_DOMAIN}

    SSLEngine on
    SSLCertificateFile ${CERT_FILE}
    SSLCertificateKeyFile ${KEY_FILE}
    ${CHAIN_DIRECTIVE}

    # /api goes directly to the backend container -- frontend's own nginx
    # config has no /api routing of its own (it's a pure static-file SPA
    # server), so this must be handled at the Apache layer. Must come
    # BEFORE the catch-all "/" rule below, since Apache matches ProxyPass
    # rules in the order they appear.
    ProxyPreserveHost On
    ProxyPass /api/ http://127.0.0.1:8080/api/
    ProxyPassReverse /api/ http://127.0.0.1:8080/api/

    ProxyPass / http://127.0.0.1:${PROXY_PORT}/
    ProxyPassReverse / http://127.0.0.1:${PROXY_PORT}/

    ErrorLog ${LOG_DIR}/salesloft-ssl-error.log
    CustomLog ${LOG_DIR}/salesloft-ssl-access.log combined
</VirtualHost>
EOF

if [ "$PKG_FAMILY" == "deb" ]; then
  a2enmod rewrite >/dev/null 2>&1 || true
  ln -sf "$VHOST_FILE" "/etc/apache2/sites-enabled/salesloft.conf"
fi

# ---- 5. Test config, restart only if something actually changed ------------
log "Testing Apache configuration..."
if [ "$PKG_FAMILY" == "rpm" ]; then
  apachectl configtest
else
  apache2ctl configtest
fi

if [ "$CONTENT_CHANGED" -eq 1 ]; then
  log "Restarting $APACHE_SVC..."
  systemctl restart "$APACHE_SVC"
else
  log "No cert/key changes -- reloading (not restarting) $APACHE_SVC to pick up any vhost edits."
  systemctl reload "$APACHE_SVC"
fi

log "Done. https://${SERVER_DOMAIN} -> 127.0.0.1:${PROXY_PORT}. HTTP redirects to HTTPS."
log "NOTE: confirm the EC2 security group allows inbound port 443."
log "NOTE: also update CORS_ALLOWED_ORIGINS in .env to include https://${SERVER_DOMAIN}"
