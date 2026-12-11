# Backend

API de InformaticRepair con Java 21, Spring Boot, Maven y PostgreSQL. Flyway aplica migraciones al arrancar. Ejecuta `mvn spring-boot:run` desde esta carpeta. La configuración local se lee de `../.env`. `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` permiten configurar otra base.

El panel usa sesiones HTTP y requiere el token CSRF para acceder, cerrar sesión o modificar una incidencia. El endpoint de automatización acepta una clave independiente y limita el seguimiento al chat que registró la solicitud. El [contrato OpenAPI](../docs/api/openapi.yaml) describe cada ruta.

Al registrar una incidencia, el backend programa el análisis si DeepSeek está configurado. El panel muestra la categoría, la prioridad sugerida, las posibles causas, las verificaciones y el tiempo medido. Si el proveedor falla, el registro sigue disponible para atención manual. Los resultados de IA requieren revisión técnica.

El cambio de estado, el historial y la notificación pendiente se guardan en una sola transacción. El despachador entrega notificaciones mediante el token de Telegram y reintenta errores temporales. Para investigar avisos sin entregar, consulta en PostgreSQL las columnas `attempts`, `next_attempt_at`, `sent_at` y `failed_at` de `telegram_notifications`. Telegram puede recibir un duplicado si acepta el mensaje y se pierde la confirmación antes de marcarlo enviado.

## Estructura

Cada feature agrupa sus capas internas; `core` y `client` son transversales.

```
pe.informaticrepair.api
├── core/        configuración y utilidades compartidas (CORS, tareas programadas, TextUtils)
├── client/      integraciones externas: ai (interfaz AiClient), deepseek, telegram
├── auth/        controller · dto · entity · repository · service (+ impl) · config
├── customer/    entity · repository · service (+ impl)
├── incident/    controller · dto · entity · enums · mapper · repository · service (+ impl) · config
└── telegram/    controller · dto · entity · repository · service (+ impl) · config
```

El controller solo valida y delega en la interfaz del service; la lógica y las transacciones viven en `service/impl`. Los repositories son Spring Data JPA y las entidades se mapean a las tablas de Flyway (`ddl-auto=none`). Los DTO evitan exponer entidades por la API. Para cambiar de proveedor de IA basta con otra implementación de `AiClient`.
