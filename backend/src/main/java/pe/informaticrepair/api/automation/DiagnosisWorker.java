package pe.informaticrepair.api.automation;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import pe.informaticrepair.api.incident.infrastructure.IncidentRepository;
import tools.jackson.core.JacksonException;

@Component
public class DiagnosisWorker {
    private static final Logger LOGGER = LoggerFactory.getLogger(DiagnosisWorker.class);
    private final IncidentRepository incidents;
    private final GeminiClient gemini;

    public DiagnosisWorker(IncidentRepository incidents, GeminiClient gemini) {
        this.incidents = incidents;
        this.gemini = gemini;
    }

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void classify() {
        if (!gemini.configured()) {
            return;
        }
        incidents.nextDiagnosis().ifPresent(job -> {
            long start = System.nanoTime();
            GeminiClient.Diagnosis result;
            try {
                result = gemini.diagnose(job.deviceType(), job.description());
            } catch (RestClientException | IllegalArgumentException | JacksonException exception) {
                incidents.failDiagnosis(job.id(), elapsed(start));
                LOGGER.warn("No se pudo clasificar la incidencia {} ({})", job.id(),
                        exception.getClass().getSimpleName());
                return;
            }
            incidents.completeDiagnosis(job.id(), result.category(), result.priority(), result.causes(),
                    result.recommendations(), elapsed(start));
        });
    }

    private static long elapsed(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
