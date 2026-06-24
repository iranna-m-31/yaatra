#!/usr/bin/env bash
# Publish jsonapi-openapi plugin + starter to ~/.m2 for local yaatraa builds.
set -euo pipefail

JSONAPI_REPO="${JSONAPI_REPO:-../jsonapi-openapi-spring}"

if [[ ! -d "$JSONAPI_REPO" ]]; then
  echo "Error: jsonapi-openapi-spring not found at $JSONAPI_REPO"
  echo "Set JSONAPI_REPO to the path of the jsonapi-openapi-spring checkout."
  exit 1
fi

echo "Publishing com.jsonapi.openapi artifacts to mavenLocal from $JSONAPI_REPO ..."
(cd "$JSONAPI_REPO" && ./gradlew -PpublishOnly=true publishLibrariesToMavenLocal)
echo "Done. You can now run: ./gradlew bootRun"
