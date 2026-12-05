#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MVNW="$ROOT_DIR/tampilan-awal/mvnw"
POM="$ROOT_DIR/tampilan-awal/pom.xml"

if [[ ! -f "$MVNW" ]]; then
  echo "[ERROR] Maven Wrapper tidak ditemukan di: $MVNW" >&2
  exit 1
fi

if [[ $# -eq 0 ]]; then
  sh "$MVNW" -q -f "$POM" compile exec:java -Dexec.mainClass="arenaforge.db.DbSyncCli"
else
  sh "$MVNW" -q -f "$POM" compile exec:java -Dexec.mainClass="arenaforge.db.DbSyncCli" -Dexec.args="$*"
fi
