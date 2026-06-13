#!/usr/bin/env bash
#
# Convenience launcher for the Courier Tracking application.
#
#   ./run.sh            -> run locally (Maven wrapper if present, else mvn)
#   ./run.sh docker     -> build and run via docker-compose
#   ./run.sh test       -> run the test suite
#
set -euo pipefail
cd "$(dirname "$0")"

MODE="${1:-local}"

mvn_cmd() {
  if [[ -x ./mvnw ]]; then echo "./mvnw"; else echo "mvn"; fi
}

case "$MODE" in
  docker)
    echo ">> Building and starting via docker-compose..."
    docker compose up --build
    ;;
  test)
    echo ">> Running tests..."
    $(mvn_cmd) -B test
    ;;
  local)
    echo ">> Starting on http://localhost:8080 (Swagger UI: /swagger-ui.html)"
    $(mvn_cmd) -B spring-boot:run
    ;;
  *)
    echo "Usage: ./run.sh [local|docker|test]" >&2
    exit 1
    ;;
esac
