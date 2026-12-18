#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="$ROOT/build"
CLASSES_DIR="$BUILD_DIR/classes"
JAR_PATH="$BUILD_DIR/college-course-registration.jar"

rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"

mapfile -t SOURCES < <(find "$ROOT/src" -name "*.java")
javac -encoding UTF-8 -d "$CLASSES_DIR" "${SOURCES[@]}"
jar --create --file "$JAR_PATH" --main-class com.college.main.Main -C "$CLASSES_DIR" .

echo "Build succeeded: $JAR_PATH"
