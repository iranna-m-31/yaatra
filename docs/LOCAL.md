# Local development

Run Yaatraa on your machine for day-to-day coding. The app runs via Gradle; only **Redis** and **Restate** run in Docker.

**Time:** ~2 minutes after prerequisites are installed.

---

## Prerequisites

| Tool | Notes |
|------|--------|
| **Java 25** | `java -version` — Temurin or similar |
| **Docker Desktop** | For Redis + Restate |
| **PostgreSQL** | Local install (Postgres.app on Mac) **or** use [containerized Postgres](#option-b-postgres-in-docker) below |
| **pnpm** | Only if you edit the React UI under `src/main/client/` |
| **jsonapi-openapi libs** | Run `./scripts/bootstrap-jsonapi-maven-local.sh` once (sibling `../jsonapi-openapi-spring` repo) |

---

## Quick start (recommended)

From the **repo root**:

```bash
# 0. Publish jsonapi-openapi plugin + starter to mavenLocal (first time only)
./scripts/bootstrap-jsonapi-maven-local.sh

# 1. Create database + user (once)
./scripts/setup-local-db.sh

# 2. Apply database migrations (required before first bootRun — jOOQ codegen needs the schema)
./gradlew update

# 3. Start Redis + Restate
docker compose up -d

# 4. Start the app (API + React UI + Restate handlers in one JVM)
./gradlew bootRun
```

First startup runs Liquibase migrations (~30 s). When you see `Started YaatraaApplication`, open:

| URL | Purpose |
|-----|---------|
| http://localhost:8088/traveller | Traveller UI (map planner, booking) |
| http://localhost:8088/provider | Provider portal |
| http://localhost:8088/admin | Admin dashboard |
| http://localhost:8088/health | Health check |
| http://localhost:9070/ui/invocations | Restate admin UI |

**Default admin** (local profile): `admin@yaatraa.local` / `admin` — change in production.

Pilot regions **Coorg, Ooty, Hampi, Mysuru** are seeded automatically with places and providers.

---

## Option B: Postgres in Docker

Skip `setup-local-db.sh` if you prefer Postgres in Compose:

```bash
docker compose --profile docker-db up -d
DB_HOST=postgres ./gradlew bootRun
```

Or add to `.env` (copy from `.env.example`):

```bash
DB_HOST=postgres
DB_PORT=5432
DB_NAME=yaatraa
DB_USER=yaatraa
DB_PASSWORD=yaatraa
```

---

## Optional: Gemini AI

Itinerary enrichment and AI chat need a Google AI key:

```bash
export GEMINI_API_TOKEN=your-key
./gradlew bootRun
```

Without it, the app uses rule-based AI replies (UI shows “AI assistant” instead of “AI plans: on”).

---

## Restate registration

Local `bootRun` **auto-registers** Restate handlers on startup. If booking dispatch fails after Restate was down at boot:

```bash
./scripts/register-restate.sh
```

---

## React UI (frontend only)

```bash
cd src/main/client
pnpm install
pnpm run dev          # Vite dev server (proxies to :8088)
# or
pnpm run build        # embed into Spring static resources
```

Gradle runs `pnpm build` automatically on `bootRun` unless `MODE=test`.

---

## Tests & E2E

```bash
./gradlew test              # integration tests
./gradlew e2e               # Playwright UI suite
cd e2e && pnpm test:full-demo    # headed full-platform demo
```

---

## Stop & reset

```bash
# Stop the app — Ctrl+C in the bootRun terminal

# Stop Docker services
docker compose down

# Reset database (local Postgres)
./scripts/setup-local-db.sh   # re-run; or drop DB manually
```

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `Connection refused` on :5432 | Run `./scripts/setup-local-db.sh` or start `docker-db` profile |
| Port 8088 in use | `SERVER_PORT=8089 ./gradlew bootRun` |
| Restate dispatch / booking stuck | `docker compose up -d` then `./scripts/register-restate.sh` |
| Blank UI after code change | `cd src/main/client && pnpm run build` |
| `generateJooq` fails | Ensure Postgres is up and run `./gradlew update` first; or use committed jOOQ sources (`SKIP_JOOQ=true` for Docker-only builds) |

---

## Architecture (local)

```
Browser → Gradle bootRun (:8088 API + SPA, :9080 Restate handlers)
              ↓
    localhost PostgreSQL (:5432)
    Docker: Redis (:6379), Restate (:9070 admin, :8080 ingress)
```

For a **production-style** full stack in Docker (HTTPS, no Gradle on host), see **[Production (Docker Compose)](PRODUCTION.md)**.
