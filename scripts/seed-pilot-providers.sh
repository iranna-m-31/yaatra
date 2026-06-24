#!/usr/bin/env bash
# Ensures pilot-region providers and places exist (safe to re-run).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if [[ -f .env ]]; then
  set -a
  # shellcheck disable=SC1091
  source .env
  set +a
fi

DB_USER="${DB_USER:-yaatraa}"
DB_NAME="${DB_NAME:-yaatraa}"

echo "Seeding pilot providers via Postgres..."

docker compose --profile production exec -T postgres psql -U "$DB_USER" -d "$DB_NAME" <<'SQL'
INSERT INTO service_providers (id, user_id, business_name, category, region, latitude, longitude, service_radius_km, kyc_status, base_price, capacity, active) VALUES
('prov-coorg-stay-01', NULL, 'Coorg Mist Homestay', 'STAY', 'Coorg', 12.4200, 75.7400, 20, 'APPROVED', 2500, 12, true),
('prov-coorg-trans-01', NULL, 'Coorg Cab Services', 'TRANSPORT', 'Coorg', 12.4180, 75.7420, 50, 'APPROVED', 1800, 8, true),
('prov-coorg-trans-02', NULL, 'Coorg Shuttle Express', 'TRANSPORT', 'Coorg', 12.4150, 75.7450, 45, 'APPROVED', 1600, 6, false),
('prov-ooty-stay-01', NULL, 'Nilgiri View Resort', 'STAY', 'Ooty', 11.5050, 76.6900, 20, 'APPROVED', 2800, 15, true),
('prov-ooty-trans-01', NULL, 'Blue Mountain Cabs', 'TRANSPORT', 'Ooty', 11.5020, 76.6880, 40, 'APPROVED', 1500, 6, true),
('prov-hampi-stay-01', NULL, 'Hampi Riverside Stay', 'STAY', 'Hampi', 15.3300, 76.4650, 15, 'APPROVED', 2000, 8, true),
('prov-hampi-trans-01', NULL, 'Hampi Explorer Tours', 'TRANSPORT', 'Hampi', 15.3350, 76.4600, 35, 'APPROVED', 1200, 5, true),
('prov-mysuru-stay-01', NULL, 'Mysuru Royal Retreat', 'STAY', 'Mysuru', 12.2958, 76.6394, 20, 'APPROVED', 2400, 14, true),
('prov-mysuru-trans-01', NULL, 'Mysuru City Cabs', 'TRANSPORT', 'Mysuru', 12.2980, 76.6420, 40, 'APPROVED', 1400, 6, true)
ON CONFLICT (id) DO UPDATE SET
  business_name = EXCLUDED.business_name,
  kyc_status = 'APPROVED',
  active = EXCLUDED.active;
SQL

echo "Pilot providers seeded. Coorg stay + transport are active for booking dispatch."
