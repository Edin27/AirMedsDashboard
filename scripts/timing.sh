#!/usr/bin/env bash
# R3-S8 to R3-S10 from LO2 section 2.1.5 (MQ1), run against a real, already-running Docker
# container (not MockMvc) whose ILP_ENDPOINT points at mock-ilp-service/server.py. Request
# payloads below are built from that server's actual static fixture data
# (mock-ilp-service/data/*), not the JUnit-side fixtures used by CalcDeliveryPathR3PerformanceTest.
#
# Usage: BASE_URL=http://localhost:8080 ./scripts/timing.sh [output.csv]
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
OUT_CSV="${1:-timing.csv}"
PYTHON_BIN="${PYTHON_BIN:-$(command -v python3 || command -v python)}"

echo "scenario,dispatchCount,runIndex,elapsedMillis,httpStatus" > "$OUT_CSV"

# Appleton Tower (service point 123, lng -3.1867 lat 55.9445) has Drone 1 in
# mock-ilp-service/data: cooling, maxMoves 6000, available every day all hours. Deliveries below
# sit well east of it (increasing longitude), clear of both restricted areas (George Square and
# Edinburgh Castle in mock-ilp-service/data/restricted-areas, both west of Appleton Tower).
dispatch_json() {
  local id="$1" lngSteps="$2" latSteps="$3"
  "$PYTHON_BIN" - "$id" "$lngSteps" "$latSteps" <<'PY'
import sys, json
id_, lngSteps, latSteps = int(sys.argv[1]), int(sys.argv[2]), int(sys.argv[3])
step = 0.00015
lng = -3.1867 + lngSteps * step
lat = 55.9445 + latSteps * step
print(json.dumps({
    "id": id_,
    "requirements": {"capacity": 1.0, "cooling": True, "heating": False, "maxCost": None},
    "delivery": {"lng": lng, "lat": lat}
}))
PY
}

send_request() {
  local scenario="$1" dispatchCount="$2" runIndex="$3" body="$4"
  local response httpCode timeTotal elapsedMs
  # Bracketing two separate `date` (wall-clock) reads around the request can go negative if the
  # CI runner's system clock steps backward mid-request (NTP sync, VM clock correction) - this is
  # what produced a negative elapsedMillis in a previous run. curl's own %{time_total} is measured
  # internally by curl with a monotonic clock, entirely within the single curl process, so it
  # can't be affected by a system wall-clock adjustment the way two separate `date` calls can.
  response=$(curl -s -o /dev/null -w '%{http_code} %{time_total}' -X POST "$BASE_URL/api/v1/calcDeliveryPath" \
      -H 'Content-Type: application/json' -d "$body")
  httpCode=$(awk '{print $1}' <<< "$response")
  timeTotal=$(awk '{print $2}' <<< "$response")
  elapsedMs=$(awk -v t="$timeTotal" 'BEGIN { printf "%.0f", t * 1000 }')
  echo "$scenario,$dispatchCount,$runIndex,$elapsedMs,$httpCode" >> "$OUT_CSV"
  echo "[$scenario] dispatches=$dispatchCount run=$runIndex -> ${elapsedMs}ms (HTTP $httpCode)"
}

# R3-S8: 1 and 5 dispatches, 5 runs each (MQ1: calcDeliveryPath must finish under 30s)
for dispatchCount in 1 5; do
  for run in 1 2 3 4 5; do
    deliveries="["
    for ((i = 0; i < dispatchCount; i++)); do
      [[ $i -gt 0 ]] && deliveries+=","
      deliveries+=$(dispatch_json "$((i + 1))" "$(((i + 1) * 20 + run))" "$i")
    done
    deliveries+="]"
    send_request "R3-S8" "$dispatchCount" "$run" "$deliveries"
  done
done

# R3-S9: delivery far from every service point, out past both restricted zones (single run)
far_delivery='[{"id":1,"requirements":{"capacity":1.0,"cooling":false,"heating":false,"maxCost":null},"delivery":{"lng":-3.2100,"lat":55.9520}}]'
send_request "R3-S9" 1 1 "$far_delivery"

# R3-S10: delivery destination sits inside the George Square restricted area - genuinely
# unreachable (no move may end inside a no-fly zone) - must still finish, not hang (FR14/K5).
enclosed_delivery='[{"id":1,"requirements":{"capacity":1.0,"cooling":false,"heating":false,"maxCost":null},"delivery":{"lng":-3.188837,"lat":55.943659}}]'
send_request "R3-S10" 1 1 "$enclosed_delivery"

echo
echo "Summary (R3-S8):"
awk -F',' '
  NR==1 {next}
  $1=="R3-S8" {
    times[$2] = times[$2] " " $4
  }
  END {
    for (dc in times) {
      n = split(times[dc], arr, " ")
      for (i = 1; i <= n; i++)
        for (j = i+1; j <= n; j++)
          if (arr[i]+0 > arr[j]+0) { t = arr[i]; arr[i] = arr[j]; arr[j] = t }
      sum = 0
      for (i = 1; i <= n; i++) sum += arr[i]
      avg = sum / n
      p95idx = int((n * 0.95) + 0.999999)
      if (p95idx > n) p95idx = n
      printf "  dispatchCount=%s avgMs=%.1f p95Ms=%s\n", dc, avg, arr[p95idx]
    }
  }
' "$OUT_CSV"
