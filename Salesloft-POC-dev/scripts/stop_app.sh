#!/bin/bash
# CodeDeploy ApplicationStop hook.
#
# This hook runs from the PREVIOUS deployment's copy of the script, so on the
# very first deploy it does not exist and CodeDeploy skips it. Every guard below
# exists because a non-zero exit here fails the deployment before it starts.
set -uo pipefail

APP_DIR="${APP_DIR:-/home/ec2-user/app}"
COMPOSE_FILE="$APP_DIR/docker-compose.yml"

if [ ! -f "$COMPOSE_FILE" ]; then
  echo "No compose file at $COMPOSE_FILE, nothing to stop."
  exit 0
fi

if docker compose version >/dev/null 2>&1; then
  COMPOSE="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  COMPOSE="docker-compose"
else
  echo "Docker Compose not installed, nothing to stop."
  exit 0
fi

# Note: no "-v". Named volumes must survive a redeploy.
$COMPOSE -f "$COMPOSE_FILE" down --remove-orphans || true

exit 0
