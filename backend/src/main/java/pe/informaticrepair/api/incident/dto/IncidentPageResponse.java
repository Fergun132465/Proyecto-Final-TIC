package pe.informaticrepair.api.incident.dto;

import java.util.List;

public record IncidentPageResponse(List<IncidentResponse> items, int page, boolean hasNext) {
}
