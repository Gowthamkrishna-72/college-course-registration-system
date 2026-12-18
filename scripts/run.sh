#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR_PATH="$ROOT/build/college-course-registration.jar"

if [[ ! -f "$JAR_PATH" ]]; then
  "$ROOT/scripts/build.sh"
fi

cd "$ROOT"
exec java -jar "$JAR_PATH"
