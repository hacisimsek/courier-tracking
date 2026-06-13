#!/usr/bin/env bash
#
# End-to-end smoke test using curl against a running instance (default :8080).
# Demonstrates entrance detection (100m + 1-minute rule) and total distance.
#
set -euo pipefail
BASE="${1:-http://localhost:8080}"

post() {
  curl -s -o /dev/null -w "  -> HTTP %{http_code}\n" \
    -X POST "$BASE/api/v1/locations" \
    -H 'Content-Type: application/json' \
    -d "$1"
}

echo "== Stores loaded =="
curl -s "$BASE/api/v1/stores" | sed 's/},{/},\n{/g'
echo

echo "== Courier enters Ataşehir MMM Migros (within 100m) =="
post '{"courierId":"courier-1","time":"2024-01-01T10:00:00Z","lat":40.9923807,"lng":29.1244229}'

echo "== Re-entry 30s later (same store, < 1 min -> NOT a new entrance) =="
post '{"courierId":"courier-1","time":"2024-01-01T10:00:30Z","lat":40.9923807,"lng":29.1244229}'

echo "== Re-entry 2 min later (> 1 min -> counts as a new entrance) =="
post '{"courierId":"courier-1","time":"2024-01-01T10:02:00Z","lat":40.9923807,"lng":29.1244229}'

echo "== A few more points (away from any store) to build up travel distance =="
post '{"courierId":"courier-1","time":"2024-01-01T10:05:00Z","lat":41.0100000,"lng":29.0500000}'
post '{"courierId":"courier-1","time":"2024-01-01T10:10:00Z","lat":41.0300000,"lng":28.9000000}'

echo
echo "== Entrances for courier-1 (expect 2) =="
curl -s "$BASE/api/v1/couriers/courier-1/entrances" | sed 's/},{/},\n{/g'
echo

echo "== Total travel distance for courier-1 =="
curl -s "$BASE/api/v1/couriers/courier-1/total-distance"
echo
