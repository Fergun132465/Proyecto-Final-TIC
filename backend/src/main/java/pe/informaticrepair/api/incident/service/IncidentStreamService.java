package pe.informaticrepair.api.incident.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface IncidentStreamService {

    /** Abre un canal SSE que recibe un evento {@code incident} cada vez que cambia una incidencia. */
    SseEmitter subscribe();
}
