package pe.informaticrepair.api.incident.service.impl;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import pe.informaticrepair.api.auth.service.UserService;
import pe.informaticrepair.api.core.config.BusinessProperties;
import pe.informaticrepair.api.core.util.TextUtils;
import pe.informaticrepair.api.customer.service.CustomerService;
import pe.informaticrepair.api.incident.dto.CountResponse;
import pe.informaticrepair.api.incident.dto.CreateIncidentRequest;
import pe.informaticrepair.api.incident.dto.ActivityResponse;
import pe.informaticrepair.api.incident.dto.ChatIncidentResponse;
import pe.informaticrepair.api.incident.dto.IncidentDetailResponse;
import pe.informaticrepair.api.incident.dto.IncidentPageResponse;
import pe.informaticrepair.api.incident.dto.IncidentResponse;
import pe.informaticrepair.api.incident.dto.IndicatorsResponse;
import pe.informaticrepair.api.incident.entity.Incident;
import pe.informaticrepair.api.incident.entity.IncidentHistory;
import pe.informaticrepair.api.incident.enums.IncidentStatus;
import pe.informaticrepair.api.incident.event.IncidentChangedEvent;
import pe.informaticrepair.api.incident.mapper.IncidentMapper;
import pe.informaticrepair.api.incident.repository.IncidentHistoryRepository;
import pe.informaticrepair.api.incident.repository.IncidentRepository;
import pe.informaticrepair.api.incident.service.IncidentService;
import pe.informaticrepair.api.telegram.service.TelegramNotificationService;

@Service
public class IncidentServiceImpl implements IncidentService {
    private final CustomerService customers;
    private final UserService users;
    private final IncidentRepository incidents;
    private final IncidentHistoryRepository history;
    private final IncidentMapper mapper;
    private final TelegramNotificationService notifications;
    private final BusinessProperties business;
    private final TransactionTemplate transactions;
    private final ApplicationEventPublisher events;

    public IncidentServiceImpl(CustomerService customers, UserService users, IncidentRepository incidents,
                               IncidentHistoryRepository history, IncidentMapper mapper,
                               TelegramNotificationService notifications, BusinessProperties business,
                               PlatformTransactionManager transactionManager, ApplicationEventPublisher events) {
        this.customers = customers;
        this.users = users;
        this.incidents = incidents;
        this.history = history;
        this.mapper = mapper;
        this.notifications = notifications;
        this.business = business;
        this.transactions = new TransactionTemplate(transactionManager);
        this.events = events;
    }

    /**
     * No es transaccional por sí mismo: si dos entregas del mismo {@code updateId} compiten, la segunda
     * viola la restricción única y se resuelve devolviendo la incidencia ya registrada.
     */
    @Override
    public IncidentResponse create(CreateIncidentRequest request, Long updateId) {
        try {
            return transactions.execute(status -> register(request, updateId));
        } catch (DataIntegrityViolationException exception) {
            if (updateId == null) {
                throw exception;
            }
            return transactions.execute(status -> incidents
                    .findByTelegramUpdateIdAndCustomerTelegramChatId(updateId, request.telegramChatId())
                    .map(mapper::toResponse)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT)));
        }
    }

    private IncidentResponse register(CreateIncidentRequest request, Long updateId) {
        if (updateId != null) {
            var existing = incidents.findByTelegramUpdateIdAndCustomerTelegramChatId(updateId,
                    request.telegramChatId());
            if (existing.isPresent()) {
                return mapper.toResponse(existing.get());
            }
        }
        var customer = customers.findOrCreate(request.telegramChatId(), request.customerFullName(), request.phone());
        String trackingCode = "IR-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 28).toUpperCase(Locale.ROOT);
        var incident = incidents.saveAndFlush(new Incident(customer, trackingCode, request.deviceType(),
                TextUtils.clean(request.deviceBrand()), TextUtils.clean(request.deviceModel()),
                request.description().strip(), updateId));

        String observation = updateId == null ? "Incidencia registrada por el personal."
                : "Incidencia registrada mediante Telegram.";
        history.save(new IncidentHistory(incident, null, null, incident.getStatus(), observation));
        events.publishEvent(new IncidentChangedEvent(IncidentChangedEvent.Type.CREATED, incident.getTrackingCode()));
        return mapper.toResponse(incident);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatIncidentResponse> listForChat(long chatId) {
        return incidents.findTop5ByCustomerTelegramChatIdOrderByCreatedAtDescIdDesc(chatId).stream()
                .map(item -> new ChatIncidentResponse(item.getTrackingCode(), describe(item),
                        item.getStatus().label(), item.getStatus().isResolved(), item.getUpdatedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentDetailResponse detail(String code) {
        String normalized = TextUtils.normalizeCode(code);
        var incident = incidents.findByTrackingCode(normalized).orElseThrow(IncidentServiceImpl::notFound);
        var entries = history.findByIncidentTrackingCodeOrderByCreatedAtDescIdDesc(normalized).stream()
                .map(mapper::toResponse).toList();
        return new IncidentDetailResponse(mapper.toResponse(incident), entries);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentPageResponse search(String term, IncidentStatus status, int page, int size) {
        String cleaned = term.strip();
        String pattern = "%" + cleaned.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        var slice = incidents.search(status, cleaned, pattern, PageRequest.of(page, size));
        return new IncidentPageResponse(slice.getContent().stream().map(mapper::toResponse).toList(),
                page, slice.hasNext());
    }

    @Override
    @Transactional(readOnly = true)
    public IndicatorsResponse indicators() {
        List<CountResponse> statuses = incidents.countByStatus().stream()
                .map(row -> new CountResponse(row.getLabel().name(), row.getTotal())).toList();
        List<CountResponse> categories = incidents.topCategories(PageRequest.of(0, 10)).stream()
                .map(row -> new CountResponse(row.getLabel(), row.getTotal())).toList();
        return new IndicatorsResponse(statuses.stream().mapToLong(CountResponse::count).sum(), statuses, categories);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityResponse> activity(int limit) {
        return history.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(0, limit)).stream()
                .map(entry -> new ActivityResponse(entry.getId(), entry.getIncident().getTrackingCode(),
                        entry.getIncident().getCustomer().getFullName(), describe(entry.getIncident()),
                        entry.getPreviousStatus() == null ? null : entry.getPreviousStatus().name(),
                        entry.getNewStatus().name(), entry.getObservation(),
                        entry.getUser() == null ? null : entry.getUser().getEmail(), entry.getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional
    public void update(String code, IncidentStatus next, String observation, String actor) {
        String normalized = TextUtils.normalizeCode(code);
        var incident = incidents.lockByTrackingCode(normalized).orElseThrow(IncidentServiceImpl::notFound);
        String note = TextUtils.clean(observation);
        IncidentStatus previous = incident.getStatus();
        IncidentStatus newStatus = next == null ? previous : next;

        if (newStatus == previous && note == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica un estado distinto o una observación.");
        }

        incident.changeStatus(newStatus);
        var user = users.findByEmail(actor).orElse(null);
        history.save(new IncidentHistory(incident, user, previous, newStatus, note));
        events.publishEvent(new IncidentChangedEvent(IncidentChangedEvent.Type.UPDATED, normalized));
        if (newStatus != previous) {
            notifications.enqueue(incident.getId(), incident.getCustomer().getTelegramChatId(),
                    notificationText(normalized, newStatus));
        }
    }

    private String notificationText(String code, IncidentStatus status) {
        String headline = switch (status) {
            case RECIBIDA -> "Recibimos tu equipo en InformaticRepair.";
            case LISTA_PARA_ENTREGA -> "Tu equipo está listo para entrega.";
            case ENTREGADA -> "Tu equipo fue entregado. Gracias por confiar en nosotros.";
            case CANCELADA -> "Tu solicitud fue cancelada.";
            default -> "Hay novedades en tu solicitud.";
        };
        return business.name() + "\n" + headline + "\nSolicitud " + code + "\nEstado: " + status.label();
    }

    private static String describe(Incident incident) {
        String type = incident.getDeviceType().name().toLowerCase(Locale.ROOT);
        String brand = incident.getDeviceBrand() == null ? "" : " " + incident.getDeviceBrand();
        String model = incident.getDeviceModel() == null ? "" : " " + incident.getDeviceModel();
        return type + brand + model;
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada.");
    }
}
