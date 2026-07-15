#!/usr/bin/env bash
# One-time setup: install Docker Compose plugin for sudo/root
set -euo pipefail

if [[ ! -f "$HOME/.docker/cli-plugins/docker-compose" ]]; then
  echo "Installing compose plugin to ~/.docker/cli-plugins..."
  mkdir -p "$HOME/.docker/cli-plugins"
  curl -fsSL "https://github.com/docker/compose/releases/download/v2.32.4/docker-compose-linux-x86_64" \
    -o "$HOME/.docker/cli-plugins/docker-compose"
  chmod +x "$HOME/.docker/cli-plugins/docker-compose"
fi

echo "Installing compose plugin for sudo..."
sudo mkdir -p /usr/local/lib/docker/cli-plugins
sudo cp "$HOME/.docker/cli-plugins/docker-compose" /usr/local/lib/docker/cli-plugins/docker-compose
sudo chmod +x /usr/local/lib/docker/cli-plugins/docker-compose

echo "Adding user to docker group (if not already)..."
sudo usermod -aG docker "$USER" 2>/dev/null || true

echo ""
echo "Done. Verify:"
sudo docker compose version
echo ""
echo "Next steps:"
echo "  1. Run:  newgrp docker"
echo "  2. Then: DOCKER_BUILDKIT=1 docker compose up --build -d"
echo ""
echo "Or use sudo directly:"
echo "  sudo DOCKER_BUILDKIT=1 docker compose up --build -d analytics alert"
