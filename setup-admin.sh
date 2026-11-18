#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src -name "*.java" -print | sort > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
rm sources.txt
java -cp "out:lib/*" pharmacie.SetupAdmin
