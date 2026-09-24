#!/bin/bash
set -e

echo "Preparing deployment target..."

# Bootstrap host dependencies first (Docker, docker-compose, AWS CLI,
# CodeDeploy agent) -- idempotent, safe on every deploy. Everything after
# this line assumes these are present.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -f "${SCRIPT_DIR}/install_dependencies.sh" ]; then
  bash "${SCRIPT_DIR}/install_dependencies.sh"
else
  echo "WARNING: install_dependencies.sh not found next to prepare.sh, skipping bootstrap." >&2
fi

# Ensure app directory exists (first-ever deployment won't have it yet)
# NOTE: this instance's AMI is Ubuntu -- home dir is /home/ubuntu, not
# /home/ec2-user (that's the Amazon Linux convention). Keep this consistent
# with appspec.yml's "destination" and the other scripts.
mkdir -p /home/ubuntu/app
mkdir -p /home/ubuntu/app/scripts

# Confirm Docker daemon is up before we go any further
if ! systemctl is-active --quiet docker; then
  echo "Docker is not running, attempting to start it..."
  systemctl start docker
fi

# Fail fast if docker-compose isn't available
if ! command -v docker-compose &> /dev/null; then
  echo "ERROR: docker-compose not found on this instance" >&2
  exit 1
fi

# .env holds secrets (DB credentials, JWT secret, etc.) and is deliberately
# NOT part of the S3 deployment bundle -- it must be created once, manually,
# directly on this instance. Fail here with a clear message rather than
# letting docker-compose fail later with a confusing "variable not set" error.
if [ ! -f /home/ubuntu/app/.env ]; then
  echo "ERROR: /home/ubuntu/app/.env not found." >&2
  echo "This file must be created manually on the instance (it holds secrets" >&2
  echo "and is intentionally excluded from the deployment bundle). Required" >&2
  echo "keys: SPRING_DATASOURCE_URL (or leave unset to default to native" >&2
  echo "host.docker.internal:5432), SPRING_DATASOURCE_USERNAME (must be" >&2
  echo "vis_user -- do not use the stale 'salesloft' default),"  >&2
  echo "SPRING_DATASOURCE_PASSWORD, JWT_SECRET, AGENT_SERVICE_URL, and" >&2
  echo "CORS_ALLOWED_ORIGINS (must list every origin -- scheme AND host --" >&2
  echo "the app will actually be accessed from, e.g. both http:// and" >&2
  echo "https:// variants of the public IP/domain if Apache serves both)." >&2
  exit 1
fi

# Export .env's values into this shell's environment so scripts below (e.g.
# setup_https_apache.sh) can read them as real env vars via ${VAR:?...},
# not just as text sitting in a file.
set -a
source /home/ubuntu/app/.env
set +a

# Ensure native PostgreSQL 18 is installed and correctly configured
# (listen_addresses, pg_hba.conf Docker-range rule) -- idempotent, self-heals
# on every deploy. Does NOT create the DB role's password if missing; see
# the script's own error message for that one-time manual step.
if [ -f "${SCRIPT_DIR}/setup_native_postgres.sh" ]; then
  bash "${SCRIPT_DIR}/setup_native_postgres.sh"
else
  echo "WARNING: setup_native_postgres.sh not found next to prepare.sh, skipping." >&2
fi

# HTTPS via Secrets Manager is OPTIONAL and only runs once you've actually
# set up the domain + stored the cert in Secrets Manager -- gated on
# SSL_SECRET_NAME being present in .env so existing IP-only deployments
# aren't broken before that rollout happens. Self-heals/rotates on every
# deploy once enabled -- rotating the secret's value and redeploying (or
# re-running this script manually) picks up the new cert automatically.
if [ -n "${SSL_SECRET_NAME:-}" ]; then
  if [ -f "${SCRIPT_DIR}/setup_https_apache.sh" ]; then
    bash "${SCRIPT_DIR}/setup_https_apache.sh"
  else
    echo "WARNING: SSL_SECRET_NAME is set but setup_https_apache.sh not found, skipping." >&2
  fi
else
  echo "SSL_SECRET_NAME not set in .env -- skipping HTTPS setup (still on HTTP-only Apache proxy)."
fi

echo "BeforeInstall checks passed."

