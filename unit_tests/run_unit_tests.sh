#!/bin/bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
PASS=0
FAIL=0

run_test() {
  local name="$1"
  shift
  echo "Running: $name"
  if "$@"; then
    PASS=$((PASS + 1))
  else
    FAIL=$((FAIL + 1))
  fi
}

run_test "Logic micro-tests" bash -lc "cd \"$ROOT_DIR/unit_tests\" && python -m pytest tests"
run_test "Backend unit tests" bash -lc "cd \"$ROOT_DIR/fullstack/backend\" && mvn -q test"
run_test "Frontend unit tests" bash -lc "cd \"$ROOT_DIR/fullstack/frontend\" && npm install --legacy-peer-deps && npm test -- --watch=false --browsers=ChromeHeadless --no-progress"

echo "Backend + frontend unit suites complete."
printf "Passed: %d\n" "$PASS"
printf "Failed: %d\n" "$FAIL"

if [ "$FAIL" -eq 0 ]; then
  exit 0
else
  exit 1
fi
