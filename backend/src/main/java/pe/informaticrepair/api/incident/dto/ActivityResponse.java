package pe.informaticrepair.api.incident.dto;

import java.time.Instant;

/** Una línea del historial global: qué cambió, en qué solicitud y quién lo hizo. */
public record ActivityResponse(Long id, String trackingCode, String customerFullName, String equipo,
                               String previousStatus, String newStatus, String observation, String actor,
                               Instant createdAt) {
}
