#!/bin/bash
# ==============================================================================
# setup_apache_proxy.sh (HTTP-only)
#
# Installs and configures Apache as a reverse proxy in front of the app
# container, listening on :80 only. No TLS/certificates -- app is reached via
# the EC2 instance's public IP over plain HTTP. Idempotent -- safe to run on
# every deployment.
#
# Place under scripts/ in the repo. buildspec.yml's artifacts block
# (scripts/**/*) will pick it up automatically and ship it in the S3 bundle.
# ==============================================================================

set -e

# ---- Configuration -----------------------------------------------------
PROXY_PORT="${APP_PROXY_PORT:-8081}"
# --------------------------------------------------------------------------

log() { echo "[setup_apache_proxy] $1"; }

# ---- Detect OS family ----------------------------------------------------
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

log "Detected OS family: $PKG_FAMILY ($OS_ID)"

# ---- 1. Install Apache -----------------------------------------------------
if [ "$PKG_FAMILY" == "rpm" ]; then
  if ! rpm -q httpd &>/dev/null; then
    log "Installing httpd..."
    yum install -y httpd
  else
    log "httpd already installed, skipping."
  fi
else
  if ! dpkg -s apache2 &>/dev/null; then
    log "Installing apache2..."
    apt-get update -y
    apt-get install -y apache2
  else
    log "apache2 already installed, skipping."
  fi
  a2enmod proxy proxy_http >/dev/null 2>&1 || true
fi

systemctl enable "$APACHE_SVC" >/dev/null 2>&1 || true

# ---- 2. Enable required modules (rpm family only -- Ubuntu handled above) --
if [ "$PKG_FAMILY" == "rpm" ]; then
  for mod_conf in /etc/httpd/conf.modules.d/*.conf; do
    sed -i \
      -e 's/^#\(LoadModule proxy_module .*\)/\1/' \
      -e 's/^#\(LoadModule proxy_http_module .*\)/\1/' \
      "$mod_conf" 2>/dev/null || true
  done
fi

# ---- 3. Write HTTP-only VirtualHost config ---------------------------------
VHOST_FILE="$VHOST_DIR/salesloft.conf"
mkdir -p "$LOG_DIR"

log "Writing VirtualHost config to $VHOST_FILE"
cat > "$VHOST_FILE" <<EOF
<VirtualHost *:80>
    ServerName _default_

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

    ErrorLog ${LOG_DIR}/salesloft-error.log
    CustomLog ${LOG_DIR}/salesloft-access.log combined
</VirtualHost>
EOF

if [ "$PKG_FAMILY" == "deb" ]; then
  ln -sf "$VHOST_FILE" "/etc/apache2/sites-enabled/salesloft.conf"
  rm -f /etc/apache2/sites-enabled/000-default.conf 2>/dev/null || true
fi

# ---- 4. Test config and restart --------------------------------------------
log "Testing Apache configuration..."
if [ "$PKG_FAMILY" == "rpm" ]; then
  apachectl configtest
else
  apache2ctl configtest
fi

log "Restarting $APACHE_SVC..."
systemctl restart "$APACHE_SVC"

log "Done. Apache is proxying :80 -> 127.0.0.1:${PROXY_PORT} (HTTP only)"
log "NOTE: confirm the EC2 security group allows inbound port 80."
log "App reachable at: http://<instance-public-ip>/"
