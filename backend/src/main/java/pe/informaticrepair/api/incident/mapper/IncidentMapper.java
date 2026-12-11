package pe.informaticrepair.api.incident.mapper;

import java.util.List;
import org.springframework.stereotype.Component;
import pe.informaticrepair.api.incident.dto.IncidentHistoryResponse;
import pe.informaticrepair.api.incident.dto.IncidentResponse;
import pe.informaticrepair.api.incident.entity.Incident;
import pe.informaticrepair.api.incident.entity.IncidentHistory;

/** Convierte entidades en DTO. Debe usarse dentro de la transacción del servicio. */
@Component
public class IncidentMapper {

    public IncidentResponse toResponse(Incident incident) {
        var customer = incident.getCustomer();
        return new IncidentResponse(incident.getTrackingCode(), incident.getDeviceType(),
                incident.getDeviceBrand(), incident.getDeviceModel(), incident.getDescription(),
                incident.getCategory(), incident.getPriority(), incident.getStatus(),
                incident.getCreatedAt(), incident.getUpdatedAt(), customer.getFullName(), customer.getPhone(),
                incident.getAiState().name(), incident.getAiProcessingMs(),
                orEmpty(incident.getAiPossibleCauses()), orEmpty(incident.getAiRecommendations()));
    }

    public IncidentHistoryResponse toResponse(IncidentHistory entry) {
        return new IncidentHistoryResponse(
                entry.getPreviousStatus() == null ? null : entry.getPreviousStatus().name(),
                entry.getNewStatus().name(), entry.getObservation(),
                entry.getUser() == null ? null : entry.getUser().getEmail(), entry.getCreatedAt());
    }

    private static List<String> orEmpty(List<String> values) {
        return values == null ? List.of() : values;
    }
}
