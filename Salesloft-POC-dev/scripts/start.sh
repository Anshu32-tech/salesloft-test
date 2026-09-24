#!/bin/bash
set -e

# Only stop/recreate backend + frontend -- db's image never changes on a
# code redeploy, and restarting it needlessly causes a brief outage plus
# noisy (harmless) connection-reset warnings in the backend's logs as
# Hikari reconnects. "docker-compose up -d" with no db changes will start
# db fresh only if it isn't already running (e.g. very first deploy).
echo "Stopping backend and frontend..."
docker-compose --env-file /home/ubuntu/app/.env -f /home/ubuntu/app/docker-compose.yml stop backend frontend
docker-compose --env-file /home/ubuntu/app/.env -f /home/ubuntu/app/docker-compose.yml rm -f backend frontend

echo "Starting all services (db left running if already healthy)..."
docker-compose --env-file /home/ubuntu/app/.env -f /home/ubuntu/app/docker-compose.yml up -d

echo "Cleaning up old images..."
docker image prune -f

echo "ApplicationStart complete."
