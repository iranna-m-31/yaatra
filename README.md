# Yaatraa

Travel planning monolith for Coorg, Ooty, and Hampi — JSON:API backend, embedded React UI (Leaflet map planner), Spring AI itinerary variants, Restate booking dispatch, and PostgreSQL persistence.

## Usage guides

| | Guide | Command |
|---|--------|---------|
| **Local dev** (~2 min) | [docs/LOCAL.md](docs/LOCAL.md) | `./scripts/setup-local-db.sh && docker compose up -d && ./gradlew bootRun` |
| **Production** (~5 min) | [docs/PRODUCTION.md](docs/PRODUCTION.md) | `cp .env.example .env && docker compose --profile production up -d --build` |

Full index: [docs/README.md](docs/README.md)

## First-time setup (Maven local)

Yaatraa depends on the **jsonapi-openapi** Gradle plugin and Spring Boot starter. Until they are on Maven Central, publish them from the sibling repo once:

```bash
./scripts/bootstrap-jsonapi-maven-local.sh
# or manually:
# cd ../jsonapi-openapi-spring && ./gradlew -PpublishOnly=true publishLibrariesToMavenLocal
```

Requires a checkout of [jsonapi-openapi-spring](../jsonapi-openapi-spring) at `../jsonapi-openapi-spring` (or set `JSONAPI_REPO`).

## Stack

| Layer | Technology |
|-------|------------|
| API | OpenAPI 3.1 + jsonapi-openapi starter |
| Backend | Spring Boot 4, Java 25, JDBC, Liquibase |
| Jobs | Restate.dev 2.5 handlers |
| UI | React 19, MUI 7, Vite, react-leaflet |
| Data | PostgreSQL (+ PostGIS in docker-compose) |

## Quick start

See **[docs/LOCAL.md](docs/LOCAL.md)** for the full local guide. Short version:

```bash
./scripts/bootstrap-jsonapi-maven-local.sh   # first time only
./scripts/setup-local-db.sh          # creates DB + user on your Mac Postgres
./gradlew update                     # apply Liquibase migrations (once, before first bootRun)
docker compose up -d                 # Redis + Restate only
./gradlew bootRun       # API :8088 + Restate handlers :9080 (same JVM)
./scripts/register-restate.sh        # only if auto-register is disabled or Restate was down at startup
```

Copy [`.env.example`](.env.example) to `.env` if you need custom `DB_*` values.

**Production (Docker Compose + HTTPS):** [docs/PRODUCTION.md](docs/PRODUCTION.md)

**Optional containerized Postgres** (multi-arch `postgres:18-alpine`, no platform warning):

```bash
docker compose --profile docker-db up -d
export DB_HOST=postgres              # when app runs on host
```

Open http://localhost:8088/traveller

## Gradle tasks

| Task | Purpose |
|------|---------|
| `./gradlew update` | Apply Liquibase migrations (required once before first `bootRun`; jOOQ codegen needs the schema) |
| `./gradlew validateOpenApi` | CI gate — parse and validate spec |
| `./gradlew test` | Integration + Restate tests (Testcontainers) |
| `./gradlew printCoverage` | JaCoCo instruction coverage (HTML: `build/reports/jacoco/test/html/`) |
| `./gradlew e2e` | Playwright UI/UX suite (starts API on `:8088`) |
| `./gradlew bootRun` | API + SPA on :8088 and Restate handlers on :9080 (same JVM) |
| `MODE=restate ./gradlew bootRun --args='--spring.profiles.active=restate'` | Handler-only (Docker/CI; disables Spring MVC API) |

## Client build

Embedded UI lives under `src/main/client/`. Gradle runs `pnpm install` + `pnpm build` on `processResources` (skipped when `MODE=test`).

```bash
cd src/main/client && pnpm install && pnpm run build
```

## Configuration

| Property | Description |
|----------|-------------|
| `GEMINI_API_TOKEN` | Enables Spring AI itinerary enrichment |
| `JWT_SECRET` | JWT signing key (min 32 chars) |
| `RESTATE_SERVER_URL` / `RESTATE_ADMIN_URL` | Restate admin API (deployments, UI) — default `http://localhost:9070` |
| `RESTATE_INGRESS_URL` | Restate ingress for handler invocations — default `http://localhost:8080` |
| `RESTATE_INTROSPECTION_URL` | Restate introspection API base URL (optional) |
| `RESTATE_INTROSPECTION_URL_USERNAME` | Restate introspection basic-auth username |
| `RESTATE_INTROSPECTION_URL_PASSWORD` | Restate introspection basic-auth password |
| `MODE` | `local` (API + handlers in one JVM), `restate` (handler-only), `test` (CI) |
| `RESTATE_DEPLOY_URI` | URI Restate uses to reach handlers (default `http://host.docker.internal:9080` in local) |
| `yaatraa.restate.auto-register` | Auto-register handler on startup in local mode (default `true`) |
| `SPRING_BOOT_ADMIN_URL` | Spring Boot Admin server URL (default `http://localhost:9090`) |
| `SBA_SERVICE_URL` | URL the admin server uses to reach this instance (default `http://localhost:8088` for API) |
| `SBA_MANAGEMENT_URL` | Management actuator URL for Restate handler (default `http://localhost:8080`) |

## Monitoring

Yaatraa registers with your [Spring Boot Admin](https://codecentric.github.io/spring-boot-admin/current/) server as a client.

1. Start the admin server (separate project, port 9090): `./gradlew bootRun` in `~/Developer/admin`
2. Start yaatraa: `./gradlew bootRun` (registers as `yaatraa-api`; handlers on :9080 in the same process)
3. Open http://localhost:9090 — instance `yaatraa-api` should appear within ~30s

When running via `docker compose --profile app`, admin on the host uses `SPRING_BOOT_ADMIN_URL=http://host.docker.internal:9090` and published port URLs for scraping (see `docker-compose.yml`).

## Restate registration

Local `bootRun` starts the API and Restate handlers in one JVM (same as zeq). On startup, the `local` profile auto-registers the handler at `http://host.docker.internal:9080` so Restate in Docker can invoke it.

If registration fails (Restate not up yet), run:

```bash
./scripts/register-restate.sh
```

**Handler-only** (Docker `yaatraa-handler` service or CI):

```bash
docker compose --profile app up -d
RESTATE_DEPLOY_URI=http://yaatraa-handler:9080 ./scripts/register-restate.sh
```

Do not use `yaatraa-handler` unless that container is running — Restate cannot resolve that hostname from the host or when the service is down.

Ansible playbook: `deployment/playbook/register_restate.yml` (`HANDLER_URL`, optional `container_name`).

## Pilot data

Liquibase seeds places and service providers for Coorg, Ooty, and Hampi on first startup.
