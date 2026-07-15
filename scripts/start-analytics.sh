#!/usr/bin/env bash
# Start analytics + alert without needing 'docker compose' subcommand knowledge
set -euo pipefail

cd "$(dirname "$0")/.."

run_compose() {
  if docker compose version &>/dev/null 2>&1; then
    DOCKER_BUILDKIT=1 docker compose "$@"
  elif sudo docker compose version &>/dev/null 2>&1; then
    sudo DOCKER_BUILDKIT=1 docker compose "$@"
  elif docker-compose version &>/dev/null 2>&1; then
    DOCKER_BUILDKIT=1 docker-compose "$@"
  elif sudo docker-compose version &>/dev/null 2>&1; then
    sudo DOCKER_BUILDKIT=1 docker-compose "$@"
  else
    echo "Docker Compose not found. Run: ./scripts/fix-docker.sh"
    exit 1
  fi
}

echo "Starting analytics + alert services..."
run_compose up --build -d analytics alert

echo ""
echo "Waiting for services..."
sleep 10

echo "Health checks:"
curl -sf http://localhost:8082/actuator/health && echo "  analytics: UP" || echo "  analytics: DOWN"
curl -sf http://localhost:8083/actuator/health && echo "  alert: UP" || echo "  alert: DOWN"
curl -sf http://localhost:8080/api/v1/status/current | head -c 120 && echo ""

echo ""
echo "If dataAvailable is false, wait for next ingest poll or check:"
echo "  sudo docker logs \$(sudo docker ps -q --filter name=analytics) --tail 20"
