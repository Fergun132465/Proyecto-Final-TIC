package pe.informaticrepair.api.incident.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.informaticrepair.api.core.util.TextUtils;
import pe.informaticrepair.api.incident.dto.DiagnosisJobResponse;
import pe.informaticrepair.api.incident.dto.DiagnosisResultRequest;
import pe.informaticrepair.api.incident.entity.Incident;
import pe.informaticrepair.api.incident.event.IncidentChangedEvent;
import pe.informaticrepair.api.incident.repository.IncidentRepository;
import pe.informaticrepair.api.incident.service.DiagnosisService;

@Service
public class DiagnosisServiceImpl implements DiagnosisService {
    private final IncidentRepository incidents;
    private final ApplicationEventPublisher events;
    private final Duration claimTimeout;

    public DiagnosisServiceImpl(IncidentRepository incidents, ApplicationEventPublisher events,
                                @Value("${app.diagnosis.claim-timeout:5m}") Duration claimTimeout) {
        this.incidents = incidents;
        this.events = events;
        this.claimTimeout = claimTimeout;
    }

    @Override
    @Transactional
    public Optional<DiagnosisJobResponse> claimNext() {
        return incidents.findNextForDiagnosis(Instant.now().minus(claimTimeout)).map(incident -> {
            incident.claimDiagnosis();
            return new DiagnosisJobResponse(incident.getTrackingCode(), incident.getDeviceType(),
                    incident.getDescription());
        });
    }

    @Override
    @Transactional
    public void complete(String trackingCode, DiagnosisResultRequest result) {
        var incident = openDiagnosis(trackingCode);
        incident.completeDiagnosis(result.category(), result.priority(), result.causes(), result.recommendations(),
                incident.diagnosisElapsedMillis());
        events.publishEvent(new IncidentChangedEvent(IncidentChangedEvent.Type.DIAGNOSED, incident.getTrackingCode()));
    }

    @Override
    @Transactional
    public void fail(String trackingCode) {
        var incident = openDiagnosis(trackingCode);
        incident.failDiagnosis(incident.diagnosisElapsedMillis());
        events.publishEvent(new IncidentChangedEvent(IncidentChangedEvent.Type.DIAGNOSED, incident.getTrackingCode()));
    }

    private Incident openDiagnosis(String trackingCode) {
        var incident = incidents.lockByTrackingCode(TextUtils.normalizeCode(trackingCode))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada."));
        if (!incident.isDiagnosisOpen()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El diagnóstico de esta incidencia ya se cerró.");
        }
        return incident;
    }
}
