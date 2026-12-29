# Checklist de rotación de secretos (con overlap)

Regla dura: ningún valor real en repo, issues, PRs ni chat. Solo nombres
de variables. Contexto: scan gitleaks 2026-12-29 e issue #57.

## Principio de overlap (sin downtime)

1. Crear la credencial nueva conviviendo con la vieja (ambas válidas).
2. Desplegar la nueva en todos los consumidores y verificar.
3. Recién entonces revocar/expirar la vieja.
4. Confirmar en logs que ya nadie usa la vieja.

## Por secreto

### `JWT_SECRET`

- [ ] Generar valor nuevo fuerte fuera del repo.
- [ ] Overlap preferido: verificar temporalmente tokens firmados con el
      secreto anterior mientras se firma solo con el nuevo, durante al
      menos la vida máxima del token (`JWT_EXP_MINUTES`).
- [ ] Sin soporte dual: todos re-login; hacerlo en ventana anunciada.
- [ ] Retirar el secreto anterior y verificar que un token viejo se rechaza.

### Admin seed (hash histórico en `data.sql`, `APP_ADMIN_INVITE_CODE`)

- [ ] Cambiar la contraseña admin donde ese hash se haya sembrado.
- [ ] Sembrar admin solo por env/invite code; ningún hash en el repo.
- [ ] Rotar `APP_ADMIN_INVITE_CODE` tras cada uso de onboarding si se compartió.

### `DATABASE_PASSWORD` / `POSTGRES_PASSWORD`

- [ ] Overlap con rol nuevo: crear rol con password nueva y privilegios
      mínimos, migrar `DATABASE_USERNAME/PASSWORD`, verificar, y recién
      entonces `ALTER ROLE ... NOLOGIN` al rol viejo.
- [ ] Rotar password del mismo rol = corte breve planeado.

### `MERCADOPAGO_ACCESS_TOKEN` y `MAIL_PASSWORD`

- [ ] Crear token/credencial nueva en el panel sin borrar la actual.
- [ ] Actualizar env, verificar pago/correo de prueba, revocar la vieja.

### `POS_API_KEY` (si POS Lite valida contra el portal Gdev)

- [ ] Coordinar con el portal: acepta clave actual y anterior (overlap),
      POS envía la nueva, se verifica y se retira la anterior el mismo día.

## Cierre

- [ ] Registrar en el issue nombre, fecha y entorno. Nunca el valor.
- [ ] `gitleaks git . --redact=100 --log-opts="--all"` sin hallazgos fuera
      del allowlist conocido; `scripts/check-secrets-env.sh` en el entorno.
- [ ] Reescritura de historial solo después de rotar, coordinada; luego
      retirar commits del allowlist de `.gitleaks.toml`.

## Prevención

- `.env` ignorado por git; `.env.example` solo con nombres.
- CI `secrets-scan.yml` escanea historial completo en PRs a `dev` y a la
  rama tenant.
