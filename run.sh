#!/bin/sh
# Compiles the mod's Java sources against test stand-ins and runs the logic tests.
# Works with a normal JDK (javac) or a JRE that ships the jdk.compiler module.
set -e
cd "$(dirname "$0")"
OUT=build; rm -rf "$OUT"; mkdir -p "$OUT/classes"
if command -v javac >/dev/null 2>&1; then JAVAC="javac --release 21"; else JAVAC="java -m jdk.compiler/com.sun.tools.javac.Main"; fi   # JRE-only: no ct.sym, so no --release
find ../src/main/java stubs fakes tests -name '*.java' > "$OUT/sources.txt"
$JAVAC -Xlint:-options -encoding UTF-8 -d "$OUT/classes" @"$OUT/sources.txt"
echo "== compiled OK =="
[ "$1" = "--compile-only" ] && exit 0
java -cp "$OUT/classes" tests.Tests
