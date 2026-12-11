# InformaticRepair

Prototipo de atención técnica que registra solicitudes de reparación mediante Telegram, prepara un diagnóstico preliminar con DeepSeek y permite al personal gestionar las incidencias desde un panel web.

## Inicio local

Requiere Docker Desktop con Compose v2. El backend usa Java 21 y Maven. Para desarrollar el panel se usa Node.js 24 y npm.

1. Usa el `.env` local. Para otra instalación, copia `.env.example` a `.env` y configura las credenciales iniciales, PostgreSQL y las claves de integración. Git excluye `.env`.
2. Desde la raíz, inicia los servicios:

   ```powershell
   docker compose --env-file .env -f infra/docker/docker-compose.yml --profile apps --profile automation up -d --build
   ```

3. Abre el panel en [localhost:3000](http://localhost:3000) e inicia sesión con `APP_INITIAL_USER_EMAIL` y `APP_INITIAL_USER_PASSWORD`. PostgreSQL conserva la contraseña del usuario existente. El backend publica su [estado de salud](http://localhost:8080/actuator/health).
4. Abre [n8n](http://localhost:5678) y sigue la [guía del bot](automation/n8n/README.md). El formulario de acceso y la base de datos pueden arrancar con las credenciales externas vacías.

En esta computadora, AVG inspecciona TLS. Agrega el archivo Compose de CA local al comando para usar el certificado exportado del almacén de confianza de Windows:

```powershell
docker compose --env-file .env -f infra/docker/docker-compose.yml -f infra/docker/docker-compose.local-ca.yml --profile apps --profile automation up -d --build
```

El archivo local `.env.local-ca.pem` está excluido de Git. En otra red, usa el comando estándar o configura `LOCAL_CA_FILE` con la CA de confianza de esa red si la necesita.

Si solo necesitas el panel, ejecuta el mismo comando con `--profile apps`. Para detener los servicios conservando los datos, usa los perfiles iniciados y sustituye `up -d --build` por `down`. El proyecto de Compose usa `informaticrepair`. En esta computadora se conservan los volúmenes de datos existentes para mantener PostgreSQL y n8n al renombrar los contenedores.

## Desarrollo local

Inicia solo PostgreSQL con `docker compose --env-file .env -f infra/docker/docker-compose.yml up -d postgres`. Desde `backend`, ejecuta `mvn spring-boot:run` con Java 21. Desde `frontend`, ejecuta `npm ci` y `npm run dev`, y abre [localhost:5173](http://localhost:5173). El backend lee `../.env` desde su carpeta y Vite reenvía `/api` a `http://localhost:8080`. Si usas otro puerto, configura `SERVER_PORT` y `VITE_DEV_API_TARGET` en las terminales correspondientes.

## Validación y despliegue

- `mvn verify` comprueba la integración con el cliente DeepSeek simulado. Con `IR_INTEGRATION_TEST=true` y una base de pruebas configurada por `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`, también prueba la API HTTP y PostgreSQL. Ejecuta la prueba contra una base aislada, ya que registra incidencias y un usuario de prueba.
- Para medir exactitud de clasificación y latencia de DeepSeek con siete casos sintéticos, exporta `DEEPSEEK_API_KEY` en la terminal, activa `IR_DEEPSEEK_EVALUATION=true` y ejecuta `mvn -Dtest=DeepSeekEvaluationTest test` desde `backend`. Opcionalmente, define `DEEPSEEK_MODEL`. La prueba llama a DeepSeek y reporta resultados medidos sin incluir datos de clientes.
- GitHub Actions valida las pruebas, el frontend, Docker Compose y la importación del flujo. La [guía de CI/CD](.github/workflows/README.md) explica cómo publicar las imágenes en GHCR y desplegarlas en un servidor con Docker.
- El contrato HTTP está en [OpenAPI](docs/api/openapi.yaml).
