#!/usr/bin/env bash
# Deploy or smoke-test the production Docker Compose stack.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

CMD="${1:-deploy}"

if [[ ! -f .env ]]; then
  echo "Copy .env.example to .env and set JWT_SECRET, DB_PASSWORD, YAATRAA_ADMIN_PASSWORD"
  cp -n .env.example .env 2>/dev/null || true
  if [[ ! -f .env ]]; then
    echo "Missing .env — run: cp .env.example .env"
    exit 1
  fi
  echo "Created .env from template — edit secrets before production use."
fi

# shellcheck disable=SC1091
set -a && source .env && set +a

case "$CMD" in
  deploy)
    echo "Building and starting production stack..."
    docker compose --profile production up -d --build
    echo "Waiting for yaatraa health..."
    for i in $(seq 1 60); do
      if docker compose --profile production exec -T yaatraa curl -sf http://localhost:8080/health >/dev/null 2>&1; then
        echo "Yaatraa is healthy."
        echo "Open: http://${PUBLIC_DOMAIN:-localhost}/traveller"
        echo "Admin: http://${PUBLIC_DOMAIN:-localhost}/admin"
        exit 0
      fi
      sleep 5
    done
    echo "Health check timed out — check: docker compose --profile production logs yaatraa"
    exit 1
    ;;
  smoke)
    echo "Smoke test against running production stack..."
    BASE="http://localhost"
    CURL_OPTS=(-sfL)
    if [[ "${PUBLIC_DOMAIN:-localhost}" != "localhost" ]]; then
      BASE="https://${PUBLIC_DOMAIN}"
    else
      # Caddy auto-HTTPS on localhost redirects HTTP → HTTPS with an internal cert.
      BASE="https://localhost"
      CURL_OPTS=(-sfLk)
    fi
    curl "${CURL_OPTS[@]}" "${BASE}/health" | grep -q UP || { echo "FAIL: /health"; exit 1; }
    curl "${CURL_OPTS[@]}" "${BASE}/api/config/regions" >/dev/null || { echo "FAIL: /api/config/regions"; exit 1; }
    curl "${CURL_OPTS[@]}" "${BASE}/" | grep -qi yaatraa || curl "${CURL_OPTS[@]}" "${BASE}/" | grep -qi html || { echo "FAIL: SPA index"; exit 1; }
    echo "Smoke test passed: ${BASE}"
    ;;
  down)
    docker compose --profile production down
    ;;
  logs)
    docker compose --profile production logs -f yaatraa
    ;;
  *)
    echo "Usage: $0 {deploy|smoke|down|logs}"
    exit 1
    ;;
esac
