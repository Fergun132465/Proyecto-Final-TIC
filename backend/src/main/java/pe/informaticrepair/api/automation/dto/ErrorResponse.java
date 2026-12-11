package pe.informaticrepair.api.automation.dto;

/** Error en texto claro: el agente de IA lo lee para corregir su petición o explicarlo al cliente. */
public record ErrorResponse(String error) {
}
