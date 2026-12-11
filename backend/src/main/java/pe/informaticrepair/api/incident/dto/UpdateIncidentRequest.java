package pe.informaticrepair.api.incident.dto;

import jakarta.validation.constraints.Size;
import pe.informaticrepair.api.incident.enums.IncidentStatus;

public record UpdateIncidentRequest(IncidentStatus status, @Size(max = 4000) String observation) {
}
