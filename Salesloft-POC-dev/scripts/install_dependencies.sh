#!/bin/bash
# ==============================================================================
# install_dependencies.sh
#
# One-time (idempotent) host bootstrap for a fresh Ubuntu EC2 instance.
# Installs everything the deploy scripts need to run: Docker, Docker Compose,
# AWS CLI v2, and the CodeDeploy agent. Safe to re-run -- skips anything
# already installed.
#
# Run this manually once via SSH/Session Manager on a new instance, or wire
# it into a BeforeInstall hook so it self-heals on every deployment.
# ==============================================================================

set -e
log() { echo "[install_dependencies] $1"; }

# ---- 1. Docker Engine -------------------------------------------------------
if ! command -v docker &>/dev/null; then
  log "Installing Docker Engine..."
  sudo apt-get update -y
  sudo apt-get install -y ca-certificates curl gnupg
  sudo install -m 0755 -d /etc/apt/keyrings
  curl -fsSL https://download.docker.com/linux/ubuntu/gpg | \
    sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
  sudo chmod a+r /etc/apt/keyrings/docker.gpg

  echo \
    "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] \
    https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo $VERSION_CODENAME) stable" | \
    sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

  sudo apt-get update -y
  sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

  sudo systemctl enable docker
  sudo systemctl start docker

  # Let ubuntu user run docker without sudo (takes effect on next login/shell)
  sudo usermod -aG docker ubuntu
else
  log "Docker already installed, skipping."
fi

# ---- 2. docker-compose (standalone binary, for the "docker-compose" command) -
# The scripts in this repo call `docker-compose` (hyphenated v1 syntax) rather
# than `docker compose` (v2 plugin syntax) -- install the compatibility binary
# so existing scripts work unmodified.
if ! command -v docker-compose &>/dev/null; then
  log "Installing docker-compose standalone binary..."
  sudo curl -sL \
    "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" \
    -o /usr/local/bin/docker-compose
  sudo chmod +x /usr/local/bin/docker-compose
else
  log "docker-compose already installed, skipping."
fi

# ---- 3. AWS CLI v2 -----------------------------------------------------------
if ! command -v aws &>/dev/null; then
  log "Installing AWS CLI v2..."
  cd /tmp
  curl -s "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
  sudo apt-get install -y unzip
  unzip -q awscliv2.zip
  sudo ./aws/install
  rm -rf awscliv2.zip aws
else
  log "AWS CLI already installed, skipping."
fi

# ---- 4. CodeDeploy agent -----------------------------------------------------
if ! sudo service codedeploy-agent status &>/dev/null; then
  log "Installing CodeDeploy agent..."
  sudo apt-get update -y
  sudo apt-get install -y ruby-full wget
  cd /home/ubuntu
  wget -q https://aws-codedeploy-eu-north-1.s3.eu-north-1.amazonaws.com/latest/install
  chmod +x ./install
  sudo ./install auto
  sudo service codedeploy-agent start
  rm -f ./install
else
  log "CodeDeploy agent already installed."
  sudo service codedeploy-agent start 2>/dev/null || true
fi

log "All dependencies installed/verified."
log "Versions:"
docker --version 2>/dev/null || true
docker-compose --version 2>/dev/null || true
aws --version 2>/dev/null || true
sudo service codedeploy-agent status 2>/dev/null || true
