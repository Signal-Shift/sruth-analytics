#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

compose_cmd() {
  if docker compose version &>/dev/null; then
    echo "docker compose"
  elif docker-compose version &>/dev/null; then
    echo "docker-compose"
  else
    return 1
  fi
}

if ! command -v docker &>/dev/null; then
  echo "Error: Docker is not installed."
  echo "Install: https://docs.docker.com/engine/install/ubuntu/"
  exit 1
fi

if ! docker info &>/dev/null; then
  echo "Error: Cannot connect to the Docker daemon."
  echo ""
  echo "Try one of:"
  echo "  1. Start Docker:  sudo systemctl start docker"
  echo "  2. Add your user: sudo usermod -aG docker \$USER && newgrp docker"
  exit 1
fi

if ! COMPOSE=$(compose_cmd); then
  echo "Error: Docker Compose is not installed."
  echo ""
  echo "Option A — manual install (no sudo, works when apt is broken):"
  echo "  mkdir -p ~/.docker/cli-plugins"
  echo "  curl -fsSL https://github.com/docker/compose/releases/download/v2.32.4/docker-compose-linux-x86_64 \\"
  echo "    -o ~/.docker/cli-plugins/docker-compose"
  echo "  chmod +x ~/.docker/cli-plugins/docker-compose"
  echo ""
  echo "Option B — apt (requires working apt update):"
  echo "  sudo apt update && sudo apt install -y docker-compose-v2"
  echo ""
  echo "Then run:"
  echo "  docker compose up --build"
  exit 1
fi

echo "Using: $COMPOSE"
DOCKER_BUILDKIT=1 $COMPOSE up --build "$@"
