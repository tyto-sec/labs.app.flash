#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PACKAGE="com.flashcompany.flashlogin"
APK="$ROOT_DIR/dist/lab-flashlogin.apk"
SERIAL="${1:-${ANDROID_SERIAL:-}}"

ADB=(adb)
if [ -n "$SERIAL" ]; then
  ADB+=( -s "$SERIAL" )
fi

if [ ! -f "$APK" ]; then
  echo "erro: APK ausente em $APK. Rode scripts/build_apk.sh primeiro." >&2
  exit 1
fi

"${ADB[@]}" uninstall "$PACKAGE" >/dev/null 2>&1 || true
"${ADB[@]}" install "$APK"
"${ADB[@]}" shell am start -W -n "$PACKAGE/.ui.SplashActivity" >/dev/null
echo "Lab instalado e iniciado. Estado inicial restaurado."
