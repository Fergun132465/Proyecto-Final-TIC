# Telegram y n8n

El flujo recibe mensajes privados en n8n, los envía al backend y devuelve su respuesta en Telegram. El backend usa el mismo bot para avisar al cliente cuando cambia el estado de su solicitud.

## Conectar el bot

1. Crea un bot en BotFather. Guarda su token en `TELEGRAM_BOT_TOKEN` dentro de `.env`. En n8n crea una credencial **Telegram API** con ese mismo token.
2. En `.env`, usa una clave aleatoria para `AUTOMATION_API_KEY`. La copia local ya tiene una generada. Crea una credencial **Header Auth** en n8n con el nombre de encabezado `X-Automation-Key` y esa clave como valor.
3. Configura `GEMINI_API_KEY` para clasificación y respuestas generativas. El modelo predeterminado es `gemini-3.5-flash-lite`. Completa `BUSINESS_FAQ` con los horarios, precios referenciales y canales confirmados de la empresa. Con la clave de Gemini vacía, el bot responde con la información cargada y registra los casos para atención manual.
4. Configura `N8N_WEBHOOK_URL` con la URL **HTTPS pública** que redirige al puerto de n8n, por ejemplo `https://bot.tu-dominio.example/`. Para una prueba local puedes usar un túnel HTTPS. Si usas un proxy inverso, configura `N8N_PROXY_HOPS` con el total real de saltos y conserva las cabeceras reenviadas. Reinicia mediante `docker compose ... up -d` tras editar el entorno. [Configuración de URL webhook en n8n](https://docs.n8n.io/hosting/configuration/configuration-examples/webhook-url/).
5. Importa [informaticrepair-telegram.json](workflows/informaticrepair-telegram.json) en n8n. Asigna la credencial **Telegram API** a **Telegram · Mensaje** y **Responder en Telegram**. Asigna **Header Auth** a **API de InformaticRepair**. Con ambas aplicaciones en el mismo Compose, el nodo usa `http://backend:8080`. Si n8n está en otra infraestructura, cambia esa URL por una dirección HTTPS accesible desde su instancia.
6. Publica el flujo. Telegram mantiene un webhook por bot. Si ya hay un entorno activo con ese token, usa otro bot para las pruebas. [Telegram Trigger y webhooks](https://docs.n8n.io/integrations/builtin/trigger-nodes/n8n-nodes-base.telegramtrigger/common-issues/).

## Prueba de aceptación

1. Envía `/start` al bot y comprueba el menú. Prueba `/servicios` y una pregunta sobre horarios.
2. Envía `/registrar` para obtener la plantilla. Completa en ese mismo formato un mensaje de prueba, con el comando en la primera línea y los datos en las siguientes.
3. Copia el código generado y envía `/estado CÓDIGO`. Debe aparecer `Recibida`.
4. En el panel busca el código y revisa el diagnóstico preliminar. Si sigue en proceso, usa **Actualizar datos**. Cambia el estado a **En diagnóstico** y guarda una observación.
5. Comprueba el aviso en Telegram y vuelve a ejecutar `/estado CÓDIGO`. El historial técnico se consulta desde el panel.
