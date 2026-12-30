#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DB="$ROOT_DIR/app/src/main/assets/flashlogin.db"
TMP_DB="$(mktemp /tmp/flashlogin-seed-XXXXXX.db)"
trap 'rm -f "$TMP_DB"' EXIT

command -v sqlite3 >/dev/null 2>&1 || {
  echo "erro: sqlite3 nao encontrado no PATH" >&2
  exit 1
}

rm -f "$TMP_DB"
sqlite3 "$TMP_DB" < "$ROOT_DIR/scripts/seed_db.sql"

USERS="$(sqlite3 "$TMP_DB" 'SELECT COUNT(*) FROM users;')"
PRODUCTS="$(sqlite3 "$TMP_DB" 'SELECT COUNT(*) FROM products;')"
VAULT="$(sqlite3 "$TMP_DB" 'SELECT COUNT(*) FROM vault;')"

if [ "$USERS" != "2" ] || [ "$PRODUCTS" != "6" ] || [ "$VAULT" != "1" ]; then
  echo "erro: seed inesperado (users=$USERS products=$PRODUCTS vault=$VAULT)" >&2
  exit 1
fi

mkdir -p "$(dirname "$OUT_DB")"
cp "$TMP_DB" "$OUT_DB"
chmod 0644 "$OUT_DB"

echo "Banco deterministico gerado em: $OUT_DB"
echo "users=$USERS products=$PRODUCTS vault=$VAULT"
