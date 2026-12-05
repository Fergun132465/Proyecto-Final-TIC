# ADR-0001: Arquitectura inicial del monorepo

- **Estado:** aceptada
- **Fecha:** 2026-12-04

## Contexto

Se prepara un prototipo para automatizar la atención al cliente y la gestión de incidencias técnicas de InformaticRepair.

## Decisiones

- Organizar el repositorio como monorepo con carpetas para frontend, backend, automatización, infraestructura y documentación.
- Construir el backend como una API modular en Spring Boot, sin dividirlo inicialmente en microservicios.
- Usar React, TypeScript y Tailwind CSS para el frontend.
- Usar Java 25 LTS y Maven para el backend; Node.js 26 LTS para el frontend.
- Usar PostgreSQL con Flyway para las migraciones de esquema.
- Usar n8n para los flujos de automatización de Telegram e integrar Gemini para funciones de IA.
- Usar Docker Compose para el entorno local y GitHub Actions para CI.
- Mantener el contrato OpenAPI en `docs/api/openapi.yaml` cuando se definan los endpoints.
- Guardar las exportaciones de flujos n8n bajo `automation/n8n/workflows/`.
- Mantener las credenciales fuera del repositorio.

## CI inicial

El workflow valida Docker Compose, compila el frontend cuando existan `package.json` y `package-lock.json`, ejecuta `mvn verify` cuando exista `backend/pom.xml` y construye imágenes cuando estén disponibles sus Dockerfiles. Los pasos de aplicaciones se omiten mientras falten sus archivos de configuración.

## Pendiente

El destino de despliegue queda por definir. La publicación de imágenes y los pasos de despliegue se incorporarán después de elegirlo.
