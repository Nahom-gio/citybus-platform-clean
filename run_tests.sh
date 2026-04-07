#!/bin/bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
PASS=0
FAIL=0

to_windows_path() {
  (
    cd "$1"
    local win_path
    win_path=$(pwd -W 2>/dev/null) || win_path=""
    if [ -n "$win_path" ]; then
      printf '%s' "$win_path"
    elif command -v cygpath >/dev/null 2>&1; then
      cygpath -w "$PWD"
    else
      printf '%s' "$PWD"
    fi
  )
}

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

BACKEND_PATH="$ROOT_DIR/fullstack/backend"
FRONTEND_PATH="$ROOT_DIR/fullstack/frontend"
BACKEND_WIN_PATH=$(to_windows_path "$BACKEND_PATH")

run_test "Backend unit tests" bash -lc "MSYS_NO_PATHCONV=1 docker run --rm -v \"${BACKEND_WIN_PATH}:/app\" -w /app maven:3.9.6-eclipse-temurin-17 mvn -q test"
run_test "Frontend unit tests" bash -lc "cd \"$FRONTEND_PATH\" && npm install --legacy-peer-deps && npm test -- --watch=false --browsers=ChromeHeadless --no-progress"
run_test "API contract tests" bash -lc "cd \"$ROOT_DIR\" && python -m pip install -r API_tests/requirements.txt && API_BASE_URL=\"${API_BASE_URL:-http://localhost:8080}\" python -m pytest API_tests/api_tests.py"

printf "Passed: %d\n" "$PASS"
printf "Failed: %d\n" "$FAIL"

if [ "$FAIL" -eq 0 ]; then
  exit 0
else
  exit 1
fi
