package pe.informaticrepair.api.incident.dto;

import java.time.Instant;

public record IncidentHistoryResponse(String previousStatus, String newStatus, String observation, String actor,
                                      Instant createdAt) {
}
