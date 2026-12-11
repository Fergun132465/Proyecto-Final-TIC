package pe.informaticrepair.api.incident.application;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import pe.informaticrepair.api.automation.TelegramNotifications;
import pe.informaticrepair.api.incident.api.CreateIncidentRequest;
import pe.informaticrepair.api.incident.api.IncidentResponse;
import pe.informaticrepair.api.incident.domain.IncidentStatus;
import pe.informaticrepair.api.incident.infrastructure.CustomerRepository;
import pe.informaticrepair.api.incident.infrastructure.IncidentRepository;
import pe.informaticrepair.api.incident.infrastructure.IncidentRepository.Count;
import pe.informaticrepair.api.incident.infrastructure.IncidentRepository.CustomerStatus;
import pe.informaticrepair.api.incident.infrastructure.IncidentRepository.HistoryEntry;

@Service
public class IncidentService {
    private final CustomerRepository customers;
    private final IncidentRepository incidents;
    private final TelegramNotifications notifications;
    private final boolean analyze;

    public IncidentService(CustomerRepository customers, IncidentRepository incidents,
                           TelegramNotifications notifications, @Value("${app.gemini.key}") String geminiKey) {
        this.customers = customers;
        this.incidents = incidents;
        this.notifications = notifications;
        this.analyze = StringUtils.hasText(geminiKey);
    }

    @Transactional
    public IncidentResponse create(CreateIncidentRequest request, Long updateId) {
        if (updateId != null) {
            var existing = incidents.findByUpdate(updateId, request.telegramChatId());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        long customerId = customers.findIdByTelegramChatId(request.telegramChatId())
                .orElseGet(() -> createCustomer(request));
        String trackingCode = "IR-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 28).toUpperCase(Locale.ROOT);
        var id = incidents.insert(customerId, trackingCode, request.deviceType(), clean(request.deviceBrand()),
                clean(request.deviceModel()), request.description().strip(), updateId, analyze);

        if (id.isEmpty()) {
            return incidents.findByUpdate(updateId, request.telegramChatId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
        }

        String observation = updateId == null ? "Incidencia registrada por el personal."
                : "Incidencia registrada mediante Telegram.";
        incidents.addHistory(id.get(), null, null, IncidentStatus.RECIBIDA, observation);
        return incidents.findById(id.get());
    }

    @Transactional(readOnly = true)
    public Optional<CustomerStatus> statusForChat(String code, long chatId) {
        return incidents.statusForChat(normalizeCode(code), chatId);
    }

    @Transactional(readOnly = true)
    public Detail detail(String code) {
        String normalized = normalizeCode(code);
        var incident = incidents.findByCode(normalized).orElseThrow(IncidentService::notFound);
        return new Detail(incident, incidents.history(normalized));
    }

    @Transactional(readOnly = true)
    public Page search(String term, IncidentStatus status, int page, int size) {
        var results = incidents.search(term.strip(), status, size + 1, (long) page * size);
        return new Page(results.stream().limit(size).toList(), page, results.size() > size);
    }

    @Transactional(readOnly = true)
    public Indicators indicators() {
        var statuses = incidents.statusCounts();
        return new Indicators(statuses.stream().mapToLong(Count::count).sum(), statuses, incidents.topCategories());
    }

    @Transactional
    public void update(String code, IncidentStatus next, String observation, String actor) {
        String normalized = normalizeCode(code);
        var incident = incidents.lock(normalized).orElseThrow(IncidentService::notFound);
        String note = clean(observation);
        IncidentStatus newStatus = next == null ? incident.status() : next;

        if (newStatus == incident.status() && note == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica un estado distinto o una observación.");
        }

        incidents.update(incident.id(), newStatus);
        incidents.addHistory(incident.id(), actor, incident.status(), newStatus, note);
        if (newStatus != incident.status()) {
            notifications.enqueue(incident.id(), incident.chatId(),
                    "InformaticRepair\nSolicitud " + normalized + "\nNuevo estado: " + newStatus.label());
        }
    }

    private long createCustomer(CreateIncidentRequest request) {
        if (!StringUtils.hasText(request.customerFullName()) || !StringUtils.hasText(request.phone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica el nombre y teléfono del cliente.");
        }
        return customers.insertOrFindByTelegramChatId(
                request.customerFullName().strip(), request.telegramChatId(), request.phone().strip());
    }

    private static String clean(String value) {
        return StringUtils.hasText(value) ? value.strip() : null;
    }

    private static String normalizeCode(String code) {
        return code.strip().toUpperCase(Locale.ROOT);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada.");
    }

    public record Page(List<IncidentResponse> items, int page, boolean hasNext) {}
    public record Detail(IncidentResponse incident, List<HistoryEntry> history) {}
    public record Indicators(long total, List<Count> byStatus, List<Count> topCategories) {}
}
