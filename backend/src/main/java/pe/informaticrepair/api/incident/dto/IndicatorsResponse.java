package pe.informaticrepair.api.incident.dto;

import java.util.List;

public record IndicatorsResponse(long total, List<CountResponse> byStatus, List<CountResponse> topCategories) {
}
