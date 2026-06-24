#!/bin/bash
set -euo pipefail

compose_service_running() {
  local service="$1"
  [[ -n "$(docker compose ps "$service" --status running -q 2>/dev/null)" ]]
}

resolve_handler_url() {
  if [[ -n "${RESTATE_DEPLOY_URI:-}" ]]; then
    echo "$RESTATE_DEPLOY_URI"
    return
  fi
  if [[ -n "${1:-}" ]]; then
    echo "$1"
    return
  fi

  # Full Docker stack (--profile app): Restate reaches handler by service name.
  if compose_service_running yaatraa-handler; then
    echo "http://yaatraa-handler:9080"
    return
  fi

  # Restate in Docker, handler on host (./gradlew bootRun --spring.profiles.active=restate).
  if compose_service_running restate; then
    echo "http://host.docker.internal:9080"
    return
  fi

  echo "http://localhost:9080"
}

validate_deploy_uri() {
  local url="$1"

  if [[ "$url" == *"yaatraa-handler"* ]] && ! compose_service_running yaatraa-handler; then
    cat >&2 <<EOF
ERROR: RESTATE_DEPLOY_URI uses 'yaatraa-handler' but that container is not running.

Use one of:
  • Handler on host (gradlew):  RESTATE_DEPLOY_URI=http://host.docker.internal:9080 ./scripts/register-restate.sh
  • Handler in Docker:          docker compose --profile app up -d
                                RESTATE_DEPLOY_URI=http://yaatraa-handler:9080 ./scripts/register-restate.sh
  • Auto-detect (recommended):  ./scripts/register-restate.sh
EOF
    exit 1
  fi
}

HANDLER_URL="$(resolve_handler_url "${1:-}")"
CONTAINER_NAME="${RESTATE_CONTAINER_NAME:-}"

echo "Register Restate deployment at ${HANDLER_URL}"
validate_deploy_uri "$HANDLER_URL"

register_via_docker() {
  local container="$1"
  docker exec "$container" restate deployments register "$HANDLER_URL" --force --yes
}

if [[ -n "$CONTAINER_NAME" ]]; then
  register_via_docker "$CONTAINER_NAME"
elif compose_service_running restate; then
  docker compose exec -T restate restate deployments register "$HANDLER_URL" --force --yes
else
  RESTATE_SERVER_URL="${RESTATE_SERVER_URL:-http://localhost:9070}"
  curl -sS -X POST "${RESTATE_SERVER_URL}/deployments" \
    -H 'content-type: application/json' \
    -d "{\"uri\":\"${HANDLER_URL}\"}"
fi
