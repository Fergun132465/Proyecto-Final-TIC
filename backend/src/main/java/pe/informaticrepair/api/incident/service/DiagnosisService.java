package pe.informaticrepair.api.incident.service;

import java.util.Optional;
import pe.informaticrepair.api.incident.dto.DiagnosisJobResponse;
import pe.informaticrepair.api.incident.dto.DiagnosisResultRequest;

/** Ciclo del diagnóstico preliminar, que ejecuta el agente de IA de n8n. */
public interface DiagnosisService {

    /** Entrega la siguiente incidencia por diagnosticar y la marca como en proceso. */
    Optional<DiagnosisJobResponse> claimNext();

    void complete(String trackingCode, DiagnosisResultRequest result);

    void fail(String trackingCode);
}
