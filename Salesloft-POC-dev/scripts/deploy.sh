#!/bin/bash
set -e

echo "Logging in to ECR..."
aws ecr get-login-password --region eu-north-1 | \
  docker login --username AWS --password-stdin \
  231733667519.dkr.ecr.eu-north-1.amazonaws.com

echo "Pulling images for this build..."
# --env-file explicit rather than relying on cwd auto-discovery -- CodeDeploy
# hooks don't guarantee cwd is /home/ubuntu/app, so an implicit ".env in cwd"
# lookup can silently miss the real file and error with "variable not set".
docker-compose --env-file /home/ubuntu/app/.env -f /home/ubuntu/app/docker-compose.yml pull

echo "AfterInstall complete -- images pulled, containers not yet restarted."
