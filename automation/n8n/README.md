# Bot de Telegram y diagnóstico con IA en n8n

Toda la lógica conversacional y el diagnóstico viven en n8n; el backend solo guarda y entrega datos (`/api/v1/automation/**`, protegido con `X-Automation-Key`). Dos flujos:

| Archivo | Qué hace |
| --- | --- |
| [informaticrepair-bot-telegram.json](workflows/informaticrepair-bot-telegram.json) | Agente de IA (DeepSeek) que atiende al cliente: registra solicitudes, informa el estado y responde del FAQ. **El prompt está en el nodo «Asistente InformaticRepair» → Options → System Message.** |
| [informaticrepair-diagnostico.json](workflows/informaticrepair-diagnostico.json) | Cada 15 s toma una incidencia nueva, oculta correos y teléfonos, la clasifica con DeepSeek y guarda categoría, prioridad, causas y verificaciones. El prompt está en «Agente de diagnóstico». |

El aviso de «tu equipo está listo» lo envía el backend con el mismo bot cuando el técnico cambia el estado desde el panel.

## Conectar

1. Crea un bot en BotFather y guarda su token en `TELEGRAM_BOT_TOKEN` (`.env`).
2. Pon una clave aleatoria en `AUTOMATION_API_KEY` (`.env`).
3. Configura `N8N_WEBHOOK_URL` con la URL **HTTPS pública** de n8n (para pruebas, un túnel). Reinicia con `docker compose ... up -d`.
4. En n8n crea tres credenciales:
   - **Telegram API**: token del bot.
   - **Header Auth**: nombre `X-Automation-Key`, valor = `AUTOMATION_API_KEY`.
   - **DeepSeek**: tu API key (ya no va en el backend).
5. Importa los dos JSON (o `n8n import:workflow`), asigna las credenciales en los nodos marcados y **publica** ambos flujos. Telegram admite un webhook por bot.

## Prueba de aceptación

1. Escribe `/start` al bot: debe presentarse y ofrecer registrar, ver estado e información.
2. Pregunta por horarios: responde solo con los datos de «Configuración organizacional» del panel.
3. Registra una reparación conversando; al confirmar entrega un código `IR-…`.
4. En el panel aparece la incidencia en segundos (SSE) y, poco después, con su diagnóstico.
5. Cambia el estado a **Lista para entrega**: llega el aviso a Telegram. Pregunta «¿cómo va mi equipo?» y confirma el estado.
