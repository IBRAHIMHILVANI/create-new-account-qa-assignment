#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JUNIT_VERSION="1.10.2"
JUNIT_DIR="$ROOT_DIR/.junit"
JUNIT_JAR="$JUNIT_DIR/junit-platform-console-standalone-$JUNIT_VERSION.jar"
JUNIT_URL="https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$JUNIT_VERSION/junit-platform-console-standalone-$JUNIT_VERSION.jar"

mkdir -p "$JUNIT_DIR"
if [[ ! -f "$JUNIT_JAR" ]]; then
  echo "Downloading JUnit Platform Console $JUNIT_VERSION..."
  curl -fsSL "$JUNIT_URL" -o "$JUNIT_JAR"
fi

rm -rf "$ROOT_DIR/target"
mkdir -p "$ROOT_DIR/target/classes" "$ROOT_DIR/target/test-classes" "$ROOT_DIR/target/test-results"

main_sources=()
while IFS= read -r -d '' source_file; do
  main_sources+=("$source_file")
done < <(find "$ROOT_DIR/src/main/java" -name "*.java" -print0)

test_sources=()
while IFS= read -r -d '' source_file; do
  test_sources+=("$source_file")
done < <(find "$ROOT_DIR/src/test/java" -name "*.java" -print0)

javac -encoding UTF-8 -d "$ROOT_DIR/target/classes" "${main_sources[@]}"
javac -encoding UTF-8 -cp "$JUNIT_JAR:$ROOT_DIR/target/classes" -d "$ROOT_DIR/target/test-classes" "${test_sources[@]}"

java -jar "$JUNIT_JAR" execute \
  --class-path "$ROOT_DIR/target/classes:$ROOT_DIR/target/test-classes" \
  --scan-class-path \
  --reports-dir "$ROOT_DIR/target/test-results" \
  --fail-if-no-tests
