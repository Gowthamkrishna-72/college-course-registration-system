#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
"$ROOT/scripts/build.sh"

TEST_CLASSES_DIR="$ROOT/build/test-classes"
rm -rf "$TEST_CLASSES_DIR"
mkdir -p "$TEST_CLASSES_DIR"

mapfile -t TEST_SOURCES < <(find "$ROOT/test" -name "*.java")
javac -encoding UTF-8 -cp "$ROOT/build/classes" -d "$TEST_CLASSES_DIR" "${TEST_SOURCES[@]}"
java -cp "$ROOT/build/classes:$TEST_CLASSES_DIR" com.college.TestRunner
