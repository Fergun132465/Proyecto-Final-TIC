package pe.informaticrepair.api.incident.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.informaticrepair.api.incident.dto.ActivityResponse;
import pe.informaticrepair.api.incident.dto.CreateIncidentRequest;
import pe.informaticrepair.api.incident.dto.IncidentDetailResponse;
import pe.informaticrepair.api.incident.dto.IncidentPageResponse;
import pe.informaticrepair.api.incident.dto.IncidentResponse;
import pe.informaticrepair.api.incident.dto.IndicatorsResponse;
import pe.informaticrepair.api.incident.dto.UpdateIncidentRequest;
import pe.informaticrepair.api.incident.enums.IncidentStatus;
import pe.informaticrepair.api.incident.service.IncidentService;
import pe.informaticrepair.api.incident.service.IncidentStreamService;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService incidents;
    private final IncidentStreamService stream;

    public IncidentController(IncidentService incidents, IncidentStreamService stream) {
        this.incidents = incidents;
        this.stream = stream;
    }

    @PostMapping
    public ResponseEntity<IncidentResponse> create(@Valid @RequestBody CreateIncidentRequest request) {
        var incident = incidents.create(request, null);
        return ResponseEntity.created(URI.create("/api/v1/incidents/" + incident.trackingCode())).body(incident);
    }

    @GetMapping
    public IncidentPageResponse search(@RequestParam(defaultValue = "") @Size(max = 150) String q,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return incidents.search(q, status, page, size);
    }

    /** Canal SSE: el panel solo escucha; al recibir un evento vuelve a consultar los datos. */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return stream.subscribe();
    }

    @GetMapping("/activity")
    public List<ActivityResponse> activity(@RequestParam(defaultValue = "40") @Min(1) @Max(100) int limit) {
        return incidents.activity(limit);
    }

    @GetMapping("/indicators")
    public IndicatorsResponse indicators() {
        return incidents.indicators();
    }

    @GetMapping("/{trackingCode}")
    public IncidentDetailResponse detail(@PathVariable String trackingCode) {
        return incidents.detail(trackingCode);
    }

    @PatchMapping("/{trackingCode}")
    public ResponseEntity<Void> update(@PathVariable String trackingCode,
                                       @Valid @RequestBody UpdateIncidentRequest request, Principal actor) {
        incidents.update(trackingCode, request.status(), request.observation(), actor.getName());
        return ResponseEntity.noContent().build();
    }
}
