# Yaatraa — usage guides

Pick the guide that matches what you want to do:

| Guide | Time | What you get |
|-------|------|--------------|
| **[Local development](LOCAL.md)** | ~2 min | App on your machine at `http://localhost:8088` — hot reload via Gradle |
| **[Production (Docker Compose)](PRODUCTION.md)** | ~5 min | Full stack with HTTPS — shareable URL on a VM |

## Prerequisites (both)

- **Docker** Engine 24+ and Compose v2
- **Java 25** (local dev only — production builds Java inside Docker)
- **Git** clone of this repo

## Quick links

```bash
# Local — see LOCAL.md
./scripts/setup-local-db.sh && docker compose up -d && ./gradlew bootRun

# Production — see PRODUCTION.md
cp .env.example .env   # edit secrets, then:
docker compose --profile production up -d --build
```
