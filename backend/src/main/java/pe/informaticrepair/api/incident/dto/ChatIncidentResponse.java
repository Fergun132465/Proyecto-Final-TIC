package pe.informaticrepair.api.incident.dto;

import java.time.Instant;

/** Resumen que ve el cliente en Telegram de una de sus solicitudes. */
public record ChatIncidentResponse(String trackingCode, String equipo, String estado, boolean resuelta,
                                   Instant actualizada) {
}
