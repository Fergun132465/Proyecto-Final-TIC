# ADR-0001 · Arquitectura del prototipo

Estado aceptado. Decisión inicial del 4 de diciembre de 2026, actualizada el 10 de diciembre de 2026.

## Decisiones

- Organizar el proyecto como monorepo con un backend modular en Java 21, Spring Boot y Maven. El frontend usa React, TypeScript, Tailwind CSS y Node.js 24.
- Mantener PostgreSQL como fuente de datos para usuarios, clientes, incidencias, historial y notificaciones pendientes. Flyway aplica las migraciones. Las causas y recomendaciones preliminares se guardan como arreglos JSONB.
- Recibir solo mensajes privados por el flujo Telegram de n8n. Autenticar el acceso de n8n con una clave independiente y vincular la consulta de seguimiento al chat de origen. Registrar cada actualización de alta de Telegram una sola vez.
- Proteger las consultas técnicas con sesión y las escrituras con CSRF. El panel usa el mismo origen para la interfaz y la API.
- Procesar con DeepSeek las consultas de servicio y el diagnóstico preliminar. Registrar el resultado del diagnóstico en segundo plano para que el código de seguimiento se pueda entregar al instante.
- Encolar avisos a Telegram en la misma transacción que actualiza el estado. Conservar el historial y reintentar los avisos ante errores temporales.
- Ejecutar el prototipo con Docker Compose. Verificar Java, PostgreSQL, el frontend y n8n en GitHub Actions. Publicar las imágenes en GHCR y desplegar mediante un runner de producción configurado para el proyecto.
- Documentar el [contrato HTTP](../../api/openapi.yaml) y guardar las exportaciones de flujos bajo `automation/n8n/workflows/`. Mantener las credenciales en el entorno de ejecución y n8n.
