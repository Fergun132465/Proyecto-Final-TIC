# CI/CD

## Flujo de ramas

- **`ci.yml`** se ejecuta en cada Pull Request hacia `develop`/`Develop` o `main`, y en cada push a `develop`/`Develop`.
  - **Frontend**: instala dependencias, ejecuta tests si existen (`npm run test --if-present`) y compila TypeScript + Vite (`npm run build`).
  - **Backend**: levanta PostgreSQL 17 y ejecuta `mvn --batch-mode verify` con `IR_INTEGRATION_TEST=true`.
  - **Contenedores**: valida `docker compose config`, importa el flujo de `n8n` y prueba la construcción de las imágenes Docker de `backend` y `frontend`.

- **`release.yml`** se ejecuta automáticamente en cada push/merge a **`main`** (y manualmente desde **Actions → Publicar y desplegar**).
  1. **Verify**: reutiliza `ci.yml` sin duplicar la construcción de imágenes Docker.
  2. **Publish**: construye y publica en paralelo en GHCR usando `GITHUB_TOKEN` (sin PAT adicional):
     - `ghcr.io/<owner>/<repo>/backend:latest` y `:<sha>`
     - `ghcr.io/<owner>/<repo>/frontend:latest` y `:<sha>`
  3. **Deploy**: ejecuta `railway redeploy` para ambos servicios usando el secreto `RAILWAY_TOKEN`.

## Configuración en GitHub y Railway

### Secretos y variables en GitHub Actions
- **`RAILWAY_TOKEN`** *(Secret requerido)*: Project Token generado en Railway (**Project Settings → Tokens**) para el entorno de producción.
- **`RAILWAY_BACKEND_SERVICE`** *(Variable opcional, defecto: `backend`)*: nombre o ID del servicio backend en Railway.
- **`RAILWAY_FRONTEND_SERVICE`** *(Variable opcional, defecto: `frontend`)*: nombre o ID del servicio frontend en Railway.

### Primer arranque en Railway
1. Crea el servicio **PostgreSQL** en Railway.
2. Haz el primer merge a `main` (o ejecuta manualmente **Publicar y desplegar** con `skip_deploy: true`) para publicar por primera vez las imágenes en GHCR.
3. En GitHub → **Packages**, cambia la visibilidad de `backend` y `frontend` a **Public** (si las mantienes privadas, configura credenciales GHCR con un PAT `read:packages` en Railway).
4. Crea los dos servicios en Railway desde imagen Docker:
   - `backend` → `ghcr.io/<owner>/<repo>/backend:latest`
   - `frontend` → `ghcr.io/<owner>/<repo>/frontend:latest`
5. Variables mínimas recomendadas en Railway:
   - **Backend**:
     - `DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}`
     - `DB_USERNAME=${{Postgres.PGUSER}}`
     - `DB_PASSWORD=${{Postgres.PGPASSWORD}}`
     - `APP_COOKIE_SECURE=true`
     - `APP_INITIAL_USER_EMAIL`, `APP_INITIAL_USER_NAME`, `APP_INITIAL_USER_PASSWORD`
     - `AUTOMATION_API_KEY`, `TELEGRAM_BOT_TOKEN`, `DEEPSEEK_API_KEY` (según integraciones activas)
   - **Frontend**:
     - `BACKEND_URL=http://backend.railway.internal:8080` (o la URL HTTPS pública del backend en Railway; Nginx hará el proxy `/api/` bajo el mismo origen para mantener las cookies `SameSite=Lax`).
