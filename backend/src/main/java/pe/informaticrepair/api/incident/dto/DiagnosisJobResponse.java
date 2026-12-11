package pe.informaticrepair.api.incident.dto;

import pe.informaticrepair.api.incident.enums.DeviceType;

/** Incidencia que el agente de IA debe diagnosticar. */
public record DiagnosisJobResponse(String trackingCode, DeviceType deviceType, String description) {
}
