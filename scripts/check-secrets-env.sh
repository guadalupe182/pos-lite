#!/usr/bin/env bash
# Verifica que las variables sensibles requeridas existan y no esten vacias.
# Nunca imprime valores: solo nombres faltantes o que parecen placeholder.
set -uo pipefail

required=(
  POSTGRES_PASSWORD
  DATABASE_PASSWORD
  JWT_SECRET
  APP_ADMIN_INVITE_CODE
  MERCADOPAGO_ACCESS_TOKEN
  MAIL_PASSWORD
)

missing=0
for var in "${required[@]}"; do
  value="${!var:-}"
  if [[ -z "$value" ]]; then
    echo "FALTA: $var"
    missing=1
    continue
  fi
  lower="$(printf '%s' "$value" | tr '[:upper:]' '[:lower:]')"
  case "$lower" in
    *changeme*|*dummy*|*example*|*placeholder*|*your-*|*xxxx*)
      echo "PLACEHOLDER: $var (parece valor de ejemplo, no real)"
      missing=1
      ;;
  esac
done

if [[ "$missing" -ne 0 ]]; then
  echo "Revision de env: INCOMPLETA (valores no mostrados)"
  exit 1
fi
echo "Revision de env: OK, todas las variables requeridas estan definidas (valores no mostrados)"
