# InformaticRepair

Monorepo para el prototipo de atención al cliente y gestión de incidencias técnicas de InformaticRepair.

## Componentes previstos

- `frontend/`: aplicación web con React, TypeScript y Tailwind CSS.
- `backend/`: API modular con Java y Spring Boot; versionado de esquema con Flyway.
- `automation/n8n/workflows/`: exportaciones de los flujos n8n, sin credenciales.
- `infra/docker/`: configuración local de PostgreSQL y n8n mediante Docker Compose.
- `docs/api/`: contrato OpenAPI.
- `docs/architecture/adr/`: decisiones de arquitectura.
- `.github/workflows/`: CI con GitHub Actions.

## Requisitos locales

- Git
- Docker Desktop con Docker Compose v2
- Node.js 26 LTS para el frontend
- Java 25 LTS y Maven para el backend

Los archivos `.nvmrc` y `backend/.java-version` indican las ramas seleccionadas. Se puede usar cualquier distribución OpenJDK compatible con Java 25.

## Inicio rápido

1. Copia `.env.example` como `.env` en la raíz del repositorio y ajusta sus valores.
2. Inicia PostgreSQL:

   ```powershell
   docker compose --env-file .env -f infra/docker/docker-compose.yml up -d postgres
   ```

3. Para iniciar n8n localmente:

   ```powershell
   docker compose --env-file .env -f infra/docker/docker-compose.yml --profile automation up -d
   ```

4. PostgreSQL queda disponible en `localhost:5432` y n8n en `http://localhost:5678`.

No subas `.env` al repositorio. Para detener los servicios usa el mismo comando de Compose con `down`.

## Convenciones

- Migraciones futuras de PostgreSQL en `backend/src/main/resources/db/migration/`.
- Workflows y documentación en español mientras el proyecto académico se mantenga en español.
- Mantener las claves de Telegram y Gemini en variables de entorno locales y GitHub Actions Secrets.

## Pendiente

El destino de despliegue aún no está decidido. La CI compilará las aplicaciones y construirá sus imágenes cuando se incorporen sus respectivos archivos de configuración.
