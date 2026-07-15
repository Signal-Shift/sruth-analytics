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

COMPOSE=$(compose_cmd) || { echo "Docker Compose not found"; exit 1; }

echo "=== Container status ==="
$COMPOSE ps -a

echo ""
echo "=== dashboard-api logs (last 40 lines) ==="
$COMPOSE logs dashboard-api --tail 40 2>/dev/null || echo "(no logs)"

echo ""
echo "=== analytics logs (last 20 lines) ==="
$COMPOSE logs analytics --tail 20 2>/dev/null || echo "(no logs)"

echo ""
echo "=== API health check ==="
if curl -sf http://localhost:8080/actuator/health >/dev/null 2>&1; then
  echo "OK  http://localhost:8080/actuator/health"
  curl -s http://localhost:8080/api/v1/status/current | head -c 200
  echo ""
else
  echo "FAIL  http://localhost:8080 — dashboard-api not reachable"
  echo ""
  echo "Try rebuilding and restarting:"
  echo "  DOCKER_BUILDKIT=1 docker compose up --build -d dashboard-api"
  echo "  docker compose logs -f dashboard-api"
fi
