package pe.informaticrepair.api.incident.enums;

/** Estado del diagnóstico preliminar que genera el agente de IA (n8n). */
public enum AiState {
    NO_CONFIGURADA,
    PENDIENTE,
    PROCESANDO,
    COMPLETADA,
    FALLIDA
}
