#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
SOURCES=$(mktemp "${TMPDIR:-/tmp}/pharmacare-sources.XXXXXX")
trap 'rm -f "$SOURCES"' EXIT HUP INT TERM
find src -name '*.java' -print | sort > "$SOURCES"
javac -encoding UTF-8 -cp 'lib/*' -d out "@$SOURCES"
java -cp 'out:lib/*' pharmacie.SetupAdmin
