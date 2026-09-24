#!/bin/bash
# ==============================================================================
# setup_native_postgres.sh
#
# Idempotent setup of PostgreSQL 18.4 as a NATIVE service on the EC2 host
# (not a container). Safe to re-run on every deploy -- skips anything already
# correctly configured, and only restarts Postgres if a config file actually
# changed.
#
# Why native instead of a container: this app's DB previously ran as a
# postgres:16-alpine container. It was moved to a native install to match the
# developer's local Postgres 18.4 version and avoid drift between dev and
# deployed schemas. See DB_MIGRATION_GUIDE.md for the one-time data migration
# this replaced.
#
# Run this from prepare.sh (BeforeInstall) so it self-heals on every deploy,
# same pattern as install_dependencies.sh.
# ==============================================================================

set -e
log() { echo "[setup_native_postgres] $1"; }

DB_NAME="${POSTGRES_DB:-vis_db}"
DB_USER="${SPRING_DATASOURCE_USERNAME:-vis_user}"
PG_VERSION="18"
PG_CONF_DIR="/etc/postgresql/${PG_VERSION}/main"

# ---- 1. Install PostgreSQL 18 via PGDG repo (idempotent) -------------------
if ! command -v psql &>/dev/null || ! psql --version | grep -q "18\."; then
  log "Installing PostgreSQL ${PG_VERSION} via PGDG apt repo..."
  sudo apt-get update -y
  sudo apt-get install -y curl ca-certificates postgresql-common
  sudo /usr/share/postgresql-common/pgdg/apt.postgresql.org.sh -y
  sudo apt-get update -y
  sudo apt-get install -y "postgresql-${PG_VERSION}" "postgresql-client-${PG_VERSION}"
else
  log "PostgreSQL ${PG_VERSION} already installed, skipping."
fi

sudo systemctl enable postgresql
sudo systemctl start postgresql

# ---- 2. Ensure listen_addresses = '*' (idempotent) --------------------------
CONF_CHANGED=0

if ! sudo grep -qE "^listen_addresses\s*=\s*'\*'" "${PG_CONF_DIR}/postgresql.conf"; then
  log "Setting listen_addresses = '*'..."
  sudo sed -i \
    "s/^#\?listen_addresses\s*=.*/listen_addresses = '*'/" \
    "${PG_CONF_DIR}/postgresql.conf"
  CONF_CHANGED=1
else
  log "listen_addresses already set to '*', skipping."
fi

# ---- 3. Ensure pg_hba.conf allows the full Docker private range -------------
# Using the full /12 range (172.16.0.0-172.31.255.255) rather than a specific
# subnet is required: `docker compose down && up` recreates the bridge
# network with a DIFFERENT subnet each time (172.17.x, 172.18.x, etc), and a
# narrow rule silently breaks the very next redeploy.
HBA_RULE="host    ${DB_NAME}    ${DB_USER}    172.16.0.0/12    scram-sha-256"

if ! sudo grep -qF "${DB_NAME}" "${PG_CONF_DIR}/pg_hba.conf" 2>/dev/null || \
   ! sudo grep -qF "172.16.0.0/12" "${PG_CONF_DIR}/pg_hba.conf" 2>/dev/null; then
  log "Adding pg_hba.conf rule for Docker bridge range..."
  # Remove any stale narrower rule for this db/user first (e.g. an old
  # 172.17.0.0/16-only line from a previous manual setup) before appending
  # the correct broad rule, so we don't accumulate duplicates over repeated
  # deploys.
  sudo sed -i "/^host\s\+${DB_NAME}\s\+${DB_USER}\s\+172\./d" "${PG_CONF_DIR}/pg_hba.conf"
  echo "${HBA_RULE}" | sudo tee -a "${PG_CONF_DIR}/pg_hba.conf" > /dev/null
  CONF_CHANGED=1
else
  log "pg_hba.conf already allows ${DB_NAME}/${DB_USER} from 172.16.0.0/12, skipping."
fi

if [ "$CONF_CHANGED" -eq 1 ]; then
  log "Config changed -- restarting PostgreSQL..."
  sudo systemctl restart postgresql
else
  log "No config changes needed, PostgreSQL left running as-is."
fi

# ---- 4. Ensure the database and role exist (idempotent) ---------------------
# Password is intentionally NOT set here -- if the role doesn't exist yet,
# fail with a clear message rather than creating it with a guessable
# default. The role/password must be provisioned once, manually, matching
# whatever SPRING_DATASOURCE_PASSWORD is set to in /home/ubuntu/app/.env.
ROLE_EXISTS=$(sudo -u postgres psql -tAc "SELECT 1 FROM pg_roles WHERE rolname='${DB_USER}'")
if [ "$ROLE_EXISTS" != "1" ]; then
  echo "ERROR: Postgres role '${DB_USER}' does not exist." >&2
  echo "Create it manually once on this instance, matching the password in .env:" >&2
  echo "  sudo -u postgres psql -c \"CREATE USER ${DB_USER} WITH PASSWORD '<matches .env>';\"" >&2
  exit 1
fi

DB_EXISTS=$(sudo -u postgres psql -tAc "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'")
if [ "$DB_EXISTS" != "1" ]; then
  log "Database ${DB_NAME} does not exist -- creating (owner: ${DB_USER})..."
  sudo -u postgres psql -c "CREATE DATABASE ${DB_NAME} OWNER ${DB_USER};"
else
  log "Database ${DB_NAME} already exists, skipping creation."
fi

log "Native PostgreSQL setup verified."
