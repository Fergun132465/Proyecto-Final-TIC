package pe.informaticrepair.api.incident.service;

import java.util.List;
import pe.informaticrepair.api.incident.dto.CreateIncidentRequest;
import pe.informaticrepair.api.incident.dto.ChatIncidentResponse;
import pe.informaticrepair.api.incident.dto.IncidentDetailResponse;
import pe.informaticrepair.api.incident.dto.IncidentPageResponse;
import pe.informaticrepair.api.incident.dto.IncidentResponse;
import pe.informaticrepair.api.incident.dto.ActivityResponse;
import pe.informaticrepair.api.incident.dto.IndicatorsResponse;
import pe.informaticrepair.api.incident.enums.IncidentStatus;

public interface IncidentService {

    /** Registra una incidencia. Si {@code updateId} (Telegram) ya se procesó, devuelve la existente. */
    IncidentResponse create(CreateIncidentRequest request, Long updateId);

    /** Últimas solicitudes del chat (máximo 5), con el estado que ve el cliente. */
    List<ChatIncidentResponse> listForChat(long chatId);

    IncidentDetailResponse detail(String code);

    IncidentPageResponse search(String term, IncidentStatus status, int page, int size);

    IndicatorsResponse indicators();

    /** Últimos movimientos de todas las solicitudes (máximo {@code limit}). */
    List<ActivityResponse> activity(int limit);

    /** Cambia el estado y/o agrega una observación; avisa al cliente cuando el estado cambia. */
    void update(String code, IncidentStatus next, String observation, String actor);
}
