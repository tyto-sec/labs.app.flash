#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

./gradlew --no-daemon assembleDebug

APK="$ROOT_DIR/dist/lab-flashlogin.apk"
if [ ! -f "$APK" ]; then
  echo "erro: $APK nao foi gerado" >&2
  exit 1
fi

echo "APK gerado: $APK"
ls -lh "$APK"
