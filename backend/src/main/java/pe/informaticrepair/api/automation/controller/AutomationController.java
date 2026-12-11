package pe.informaticrepair.api.automation.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.informaticrepair.api.automation.dto.AutomationIncidentRequest;
import pe.informaticrepair.api.automation.dto.AutomationIncidentResponse;
import pe.informaticrepair.api.automation.dto.FactsResponse;
import pe.informaticrepair.api.core.config.BusinessProperties;
import pe.informaticrepair.api.incident.dto.ChatIncidentResponse;
import pe.informaticrepair.api.incident.dto.CreateIncidentRequest;
import pe.informaticrepair.api.incident.dto.DiagnosisJobResponse;
import pe.informaticrepair.api.incident.dto.DiagnosisResultRequest;
import pe.informaticrepair.api.incident.service.DiagnosisService;
import pe.informaticrepair.api.incident.service.IncidentService;
import pe.informaticrepair.api.organization.service.OrganizationSettingService;

/**
 * API que consume n8n (clave {@code X-Automation-Key}, sin sesión). El bot de Telegram y el diagnóstico con IA
 * viven en n8n; el backend solo guarda y entrega datos.
 */
@RestController
@RequestMapping("/api/v1/automation")
public class AutomationController {
    private final IncidentService incidents;
    private final DiagnosisService diagnoses;
    private final OrganizationSettingService settings;
    private final BusinessProperties business;

    public AutomationController(IncidentService incidents, DiagnosisService diagnoses,
                                OrganizationSettingService settings, BusinessProperties business) {
        this.incidents = incidents;
        this.diagnoses = diagnoses;
        this.settings = settings;
        this.business = business;
    }

    /** Registra una solicitud. Si Telegram repite el mismo {@code updateId}, devuelve la ya registrada. */
    @PostMapping("/incidents")
    public AutomationIncidentResponse register(@Valid @RequestBody AutomationIncidentRequest request) {
        var incident = incidents.create(new CreateIncidentRequest(request.chatId(), request.customerFullName(),
                request.phone(), request.deviceType(), request.deviceBrand(), request.deviceModel(),
                request.description()), request.updateId());
        return new AutomationIncidentResponse(incident.trackingCode(), incident.status().label());
    }

    /** Solicitudes del cliente (por su chat). El chat lo fija n8n, nunca el modelo de IA. */
    @GetMapping("/customers/{chatId}/incidents")
    public List<ChatIncidentResponse> incidentsOf(@PathVariable long chatId) {
        return incidents.listForChat(chatId);
    }

    @GetMapping("/facts")
    public FactsResponse facts() {
        return new FactsResponse(business.name(), settings.facts());
    }

    /** 200 con la incidencia por diagnosticar, o 204 si no hay ninguna. */
    @PostMapping("/diagnoses/claim")
    public ResponseEntity<DiagnosisJobResponse> claim() {
        return diagnoses.claimNext().map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/incidents/{trackingCode}/diagnosis")
    public ResponseEntity<Void> complete(@PathVariable String trackingCode,
                                         @Valid @RequestBody DiagnosisResultRequest result) {
        diagnoses.complete(trackingCode, result);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/incidents/{trackingCode}/diagnosis/failure")
    public ResponseEntity<Void> fail(@PathVariable String trackingCode) {
        diagnoses.fail(trackingCode);
        return ResponseEntity.noContent().build();
    }
}
