package pe.informaticrepair.api.organization.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.informaticrepair.api.organization.dto.OrganizationSettingRequest;
import pe.informaticrepair.api.organization.dto.OrganizationSettingResponse;
import pe.informaticrepair.api.organization.service.OrganizationSettingService;

@RestController
@RequestMapping("/api/v1/organization-settings")
public class OrganizationSettingController {
    private final OrganizationSettingService settings;

    public OrganizationSettingController(OrganizationSettingService settings) {
        this.settings = settings;
    }

    @GetMapping
    public List<OrganizationSettingResponse> list(@RequestParam(defaultValue = "false") boolean onlyActive) {
        return settings.list(onlyActive);
    }

    @GetMapping("/{id}")
    public OrganizationSettingResponse get(@PathVariable long id) {
        return settings.get(id);
    }

    @PostMapping
    public ResponseEntity<OrganizationSettingResponse> create(@Valid @RequestBody OrganizationSettingRequest request) {
        var created = settings.create(request);
        return ResponseEntity.created(URI.create("/api/v1/organization-settings/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public OrganizationSettingResponse update(@PathVariable long id,
                                              @Valid @RequestBody OrganizationSettingRequest request) {
        return settings.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        settings.delete(id);
        return ResponseEntity.noContent().build();
    }
}
