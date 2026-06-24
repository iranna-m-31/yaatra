# Production — Docker Compose

Deploy Yaatraa as a **shareable live server**: Postgres, Redis, Restate, Spring Boot monolith, and **Caddy HTTPS** in one command.

**Time:** ~5 minutes on a fresh VM (includes first Docker build).

---

## Prerequisites

| Requirement | Details |
|-------------|---------|
| **Docker** 24+ and **Compose** v2 | [Install Docker](https://docs.docker.com/engine/install/) |
| **VM or server** | 4 GB+ RAM; ports **80** and **443** open |
| **Domain** | Real DNS name or free `*.sslip.io` (e.g. `yaatraa.203.0.113.10.sslip.io`) |

Works on Oracle Cloud Free Tier, Hetzner, any Linux host with Docker.

---

## Deploy in 3 steps

From the **repo root**:

```bash
# 1. Configure secrets
cp .env.example .env
```

Edit `.env` — **required** values:

```bash
JWT_SECRET=$(openssl rand -base64 32)          # paste into .env
DB_PASSWORD=your-strong-db-password
YAATRAA_ADMIN_PASSWORD=your-strong-admin-password
PUBLIC_DOMAIN=yaatraa.203.0.113.10.sslip.io   # or your-domain.com
```

```bash
# 2. Build and start the full stack
docker compose --profile production up -d --build

# 3. Verify (wait ~2 min on first boot for migrations)
./scripts/deploy-production.sh smoke
```

---

## URLs after deploy

| URL | Purpose |
|-----|---------|
| `https://<PUBLIC_DOMAIN>/traveller` | Main app |
| `https://<PUBLIC_DOMAIN>/admin` | Admin (use `YAATRAA_ADMIN_*` from `.env`) |
| `https://<PUBLIC_DOMAIN>/health` | Health check |
| `http://<vm-ip>:9070/ui/invocations` | Restate UI (optional; open port 9070 on firewall) |

**Local smoke test** (`PUBLIC_DOMAIN=localhost` in `.env`): use **https://localhost/traveller** (Caddy uses auto-TLS; browser may warn — safe for local testing).

---

## First-time setup

1. Log in at `/admin` with `YAATRAA_ADMIN_EMAIL` / `YAATRAA_ADMIN_PASSWORD`.
2. Approve provider KYC if any are pending.
3. Pilot providers (Coorg, Ooty, Hampi, Mysuru) are **auto-seeded** on startup.
4. Optional refresh: `./scripts/seed-pilot-providers.sh`

---

## Enable Gemini AI

In `.env`:

```bash
GEMINI_API_TOKEN=your-google-ai-key
SPRING_PROFILES_ACTIVE=prod,ai
```

Rebuild the app container:

```bash
docker compose --profile production up -d --build yaatraa
```

---

## Day-2 operations

```bash
# View app logs
./scripts/deploy-production.sh logs
# or
docker compose --profile production logs -f yaatraa

# Stop stack (keeps volumes)
./scripts/deploy-production.sh down

# Restart after .env change
docker compose --profile production up -d --build yaatraa

# Backup Postgres
docker compose --profile production exec postgres \
  pg_dump -U yaatraa yaatraa > backup-$(date +%F).sql
```

---

## Oracle Cloud Free Tier (recommended)

1. Create an **Ampere A1** VM — Ubuntu 24.04, 4 OCPU / 24 GB RAM.
2. **Ingress rules:** TCP 22, 80, 443 (9070 optional for Restate UI).
3. Install Docker on the VM.
4. Clone repo, set `.env` with `PUBLIC_DOMAIN=yaatraa.<public-ip>.sslip.io`.
5. Run `docker compose --profile production up -d --build`.

---

## Architecture

```
Internet
    ↓
Caddy (:443 TLS)
    ↓
yaatraa container (:8080 API + React SPA + :9080 Restate handlers)
    ↓
postgres · redis · restate
```

Single JVM (`MODE=prod`). Restate handlers auto-register on startup. Persistent volumes: `pgdata`, `pdf_data`, `upload_data`, `caddy_data`.

---

## Security (production profile)

- `/api/admin/e2e/reset` is **disabled**
- Startup **fails** on weak or missing `JWT_SECRET` / `YAATRAA_ADMIN_PASSWORD`
- Actuator exposes **health** and **info** only
- Rate limits on `/api/auth/*` and `/api/ai/chat`

---

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Container exits on start | `docker compose --profile production logs yaatraa` — usually missing/weak secrets in `.env` |
| Smoke test fails | Wait for health (~2 min); check `docker compose --profile production ps` |
| Blank UI | Rebuild: `docker compose --profile production up -d --build yaatraa` |
| Booking has no providers | Admin → approve KYC; or `./scripts/seed-pilot-providers.sh` |
| Restate dispatch fails | `docker compose logs restate yaatraa` — look for auto-register success |
| Postgres won't start (upgrade) | Remove old volume: `docker compose --profile production down -v` (destroys data) |

---

## Helper script

| Command | Action |
|---------|--------|
| `./scripts/deploy-production.sh deploy` | Build + start + wait for health |
| `./scripts/deploy-production.sh smoke` | Curl health, API, and SPA |
| `./scripts/deploy-production.sh down` | Stop production stack |
| `./scripts/deploy-production.sh logs` | Tail yaatraa logs |

---

For **local Gradle development** (no Docker app container), see **[Local development](LOCAL.md)**.
