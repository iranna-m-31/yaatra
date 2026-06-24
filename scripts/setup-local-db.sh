#!/usr/bin/env bash
# Create the yaatraa database and role in local PostgreSQL (Postgres.app on macOS).
set -euo pipefail

DB_NAME="${DB_NAME:-yaatraa}"
DB_USER="${DB_USER:-yaatraa}"
DB_PASSWORD="${DB_PASSWORD:-yaatraa}"
PSQL="${PSQL:-/Applications/Postgres.app/Contents/Versions/18/bin/psql}"
PGPORT="${PGPORT:-5432}"
ADMIN_DB="${PGADMIN_DB:-postgres}"

PSQL_ARGS=(-p "$PGPORT" -v ON_ERROR_STOP=1)

echo "Setting up local PostgreSQL database '${DB_NAME}' for user '${DB_USER}' (port ${PGPORT})..."

if [[ ! -x "$PSQL" ]]; then
  echo "Error: psql not found at ${PSQL}. Install Postgres.app 18 or set PSQL to your psql path." >&2
  exit 1
fi

run_psql() {
  "$PSQL" "${PSQL_ARGS[@]}" "$@"
}

# Role
run_psql -d "$ADMIN_DB" -tc "SELECT 1 FROM pg_roles WHERE rolname = '${DB_USER}'" | grep -q 1 \
  || run_psql -d "$ADMIN_DB" -c "CREATE USER ${DB_USER} WITH PASSWORD '${DB_PASSWORD}';"

# Database
run_psql -d "$ADMIN_DB" -tc "SELECT 1 FROM pg_database WHERE datname = '${DB_NAME}'" | grep -q 1 \
  || run_psql -d "$ADMIN_DB" -c "CREATE DATABASE ${DB_NAME} OWNER ${DB_USER};"

run_psql -d "$ADMIN_DB" -c "GRANT ALL PRIVILEGES ON DATABASE ${DB_NAME} TO ${DB_USER};"

# PostGIS is optional — Liquibase skips it when the extension is unavailable
if run_psql -d "$DB_NAME" -tc "SELECT 1 FROM pg_available_extensions WHERE name = 'postgis'" | grep -q 1; then
  run_psql -d "$DB_NAME" -c "CREATE EXTENSION IF NOT EXISTS postgis;"
  echo "PostGIS extension enabled."
else
  echo "PostGIS not installed locally — skipping (app uses lat/lng columns; this is fine for dev)."
fi

echo "Done. Connect with:"
echo "  jdbc:postgresql://localhost:${PGPORT}/${DB_NAME}"
echo "  user=${DB_USER} password=${DB_PASSWORD}"
