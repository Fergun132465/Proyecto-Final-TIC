package pe.informaticrepair.api.incident.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.informaticrepair.api.incident.application.IncidentService;
import pe.informaticrepair.api.incident.domain.IncidentStatus;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService incidents;

    public IncidentController(IncidentService incidents) {
        this.incidents = incidents;
    }

    @PostMapping
    public ResponseEntity<IncidentResponse> create(@Valid @RequestBody CreateIncidentRequest request) {
        var incident = incidents.create(request, null);
        return ResponseEntity.created(URI.create("/api/v1/incidents/" + incident.trackingCode())).body(incident);
    }

    @GetMapping
    public IncidentService.Page search(@RequestParam(defaultValue = "") @Size(max = 150) String q,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return incidents.search(q, status, page, size);
    }

    @GetMapping("/indicators")
    public IncidentService.Indicators indicators() {
        return incidents.indicators();
    }

    @GetMapping("/{trackingCode}")
    public IncidentService.Detail detail(@PathVariable String trackingCode) {
        return incidents.detail(trackingCode);
    }

    @PatchMapping("/{trackingCode}")
    public ResponseEntity<Void> update(@PathVariable String trackingCode, @Valid @RequestBody Update request,
                                       Principal actor) {
        incidents.update(trackingCode, request.status(), request.observation(), actor.getName());
        return ResponseEntity.noContent().build();
    }

    public record Update(IncidentStatus status, @Size(max = 4000) String observation) {}
}
