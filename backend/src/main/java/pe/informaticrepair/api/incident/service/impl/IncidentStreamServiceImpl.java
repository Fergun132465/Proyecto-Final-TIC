package pe.informaticrepair.api.incident.service.impl;

import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import pe.informaticrepair.api.incident.event.IncidentChangedEvent;
import pe.informaticrepair.api.incident.service.IncidentStreamService;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reparte los cambios de incidencias a los paneles conectados. Solo emite después del commit, para que
 * el panel nunca consulte datos que todavía no existen. El estado vive en memoria: con varias
 * instancias del backend haría falta un bus compartido (Redis, LISTEN/NOTIFY).
 */
@Service
public class IncidentStreamServiceImpl implements IncidentStreamService {
    private static final Logger LOGGER = LoggerFactory.getLogger(IncidentStreamServiceImpl.class);
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final JsonMapper json;
    private final long timeoutMillis;

    public IncidentStreamServiceImpl(JsonMapper json, @Value("${app.stream.timeout:30m}") Duration timeout) {
        this.json = json;
        this.timeoutMillis = timeout.toMillis();
    }

    @Override
    public SseEmitter subscribe() {
        var emitter = new SseEmitter(timeoutMillis);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(error -> emitters.remove(emitter));
        send(emitter, SseEmitter.event().name("connected").data("ok"));
        return emitter;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onChange(IncidentChangedEvent event) {
        var message = SseEmitter.event().name("incident").data(json.writeValueAsString(event));
        emitters.forEach(emitter -> send(emitter, message));
    }

    /** Mantiene vivas las conexiones detrás de proxies y descarta las que se cayeron. */
    @Scheduled(fixedDelayString = "${app.stream.heartbeat-ms:25000}")
    public void heartbeat() {
        emitters.forEach(emitter -> send(emitter, SseEmitter.event().comment("ping")));
    }

    /** Cierra los canales abiertos al apagar el servidor para que no retrasen la parada. */
    @PreDestroy
    void closeAll() {
        emitters.forEach(SseEmitter::complete);
        emitters.clear();
    }

    private void send(SseEmitter emitter, SseEmitter.SseEventBuilder message) {
        try {
            emitter.send(message);
        } catch (IOException | IllegalStateException exception) {
            emitters.remove(emitter);
            LOGGER.debug("Se descartó un panel desconectado ({})", exception.getClass().getSimpleName());
        }
    }
}
