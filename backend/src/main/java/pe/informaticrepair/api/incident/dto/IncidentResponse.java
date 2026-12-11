package pe.informaticrepair.api.incident.dto;

import java.time.Instant;
import java.util.List;
import pe.informaticrepair.api.incident.enums.DeviceType;
import pe.informaticrepair.api.incident.enums.IncidentPriority;
import pe.informaticrepair.api.incident.enums.IncidentStatus;

public record IncidentResponse(
        String trackingCode, DeviceType deviceType, String deviceBrand, String deviceModel,
        String description, String category, IncidentPriority priority, IncidentStatus status,
        Instant createdAt, Instant updatedAt, String customerFullName, String phone,
        String aiState, Long aiProcessingMs, List<String> possibleCauses, List<String> recommendations) {
}
