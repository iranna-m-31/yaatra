# Production deployment

This guide moved to **[Production — Docker Compose](PRODUCTION.md)**.

Quick start:

```bash
cp .env.example .env   # set JWT_SECRET, DB_PASSWORD, YAATRAA_ADMIN_PASSWORD, PUBLIC_DOMAIN
docker compose --profile production up -d --build
./scripts/deploy-production.sh smoke
```

See also: **[Local development](LOCAL.md)** · **[Docs index](README.md)**
