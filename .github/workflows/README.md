# CI/CD

`ci.yml` valida el frontend, Java 21 con PostgreSQL, la configuración de Compose, la importación del flujo n8n y las imágenes Docker.

`release.yml` se ejecuta manualmente desde **Actions → Publicar y desplegar**. Verifica el código y publica las imágenes del frontend y del backend en GHCR con el SHA del commit.

Para habilitar la opción `deploy`, registra un runner de GitHub Actions Linux con la etiqueta `informaticrepair`, acceso a Docker Compose y a los paquetes del repositorio. En el entorno GitHub `production`, define la variable `INFORMATICREPAIR_ENV_FILE` con la ruta absoluta de un `.env` del servidor. Configura allí las credenciales, la URL de n8n y, si el panel se sirve por HTTPS, `APP_COOKIE_SECURE=true`. Configura el proxy del servidor para publicar los servicios que necesites. El flujo de n8n se importa y enlaza a sus credenciales una sola vez con la guía del bot.

El despliegue actualiza las imágenes y verifica la salud del backend. Mantén fijo `COMPOSE_PROJECT_NAME` para conservar los volúmenes. Para volver a una versión publicada, usa el SHA anterior en `BACKEND_IMAGE` y `FRONTEND_IMAGE` al ejecutar Compose, comprobando antes la compatibilidad de sus migraciones.

Los valores de acceso se guardan en el archivo de entorno del servidor y en las credenciales de n8n. GHCR usa el token temporal del workflow.
