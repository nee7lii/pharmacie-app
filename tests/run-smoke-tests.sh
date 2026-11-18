#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
ROOT=$(pwd)
DIR=$(mktemp -d "${TMPDIR:-/tmp}/pharmacare-test.XXXXXX")
trap 'rm -rf "$DIR"' EXIT HUP INT TERM
find src tests/src -name '*.java' -print | sort > "$DIR/sources.txt"
javac --release 17 -encoding UTF-8 -cp 'lib/*' -d "$DIR/classes" "@$DIR/sources.txt"
java -cp "$DIR/classes:$ROOT/lib/*" pharmacie.SmokeTest
cat > "$DIR/db.properties" <<'EOC'
db.url=jdbc:pharmacare-test:memory
db.user=test
db.password=test
EOC
(cd "$DIR" && java -cp "$DIR/classes:$ROOT/lib/*" pharmacie.DashboardDAOTest)
