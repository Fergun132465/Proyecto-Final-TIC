package pe.informaticrepair.api.organization.service.impl;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.informaticrepair.api.core.config.BusinessProperties;
import pe.informaticrepair.api.organization.dto.OrganizationSettingRequest;
import pe.informaticrepair.api.organization.dto.OrganizationSettingResponse;
import pe.informaticrepair.api.organization.entity.OrganizationSetting;
import pe.informaticrepair.api.organization.repository.OrganizationSettingRepository;
import pe.informaticrepair.api.organization.service.OrganizationSettingService;

@Service
public class OrganizationSettingServiceImpl implements OrganizationSettingService {
    private final OrganizationSettingRepository settings;
    private final BusinessProperties business;

    public OrganizationSettingServiceImpl(OrganizationSettingRepository settings, BusinessProperties business) {
        this.settings = settings;
        this.business = business;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationSettingResponse> list(boolean onlyActive) {
        var rows = onlyActive ? settings.findByActiveTrueOrderBySortOrderAscIdAsc()
                : settings.findAllByOrderBySortOrderAscIdAsc();
        return rows.stream().map(OrganizationSettingServiceImpl::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationSettingResponse get(long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public OrganizationSettingResponse create(OrganizationSettingRequest request) {
        String title = request.title().strip();
        if (settings.existsByTitleIgnoreCase(title)) {
            throw duplicated();
        }
        var setting = new OrganizationSetting(title, request.content().strip(),
                request.sortOrder() == null ? 0 : request.sortOrder(),
                request.active() == null || request.active());
        return toResponse(settings.saveAndFlush(setting));
    }

    @Override
    @Transactional
    public OrganizationSettingResponse update(long id, OrganizationSettingRequest request) {
        var setting = find(id);
        String title = request.title().strip();
        if (settings.existsByTitleIgnoreCaseAndIdNot(title, id)) {
            throw duplicated();
        }
        setting.change(title, request.content().strip(),
                request.sortOrder() == null ? setting.getSortOrder() : request.sortOrder(),
                request.active() == null ? setting.isActive() : request.active());
        return toResponse(settings.saveAndFlush(setting));
    }

    @Override
    @Transactional
    public void delete(long id) {
        settings.delete(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public String facts() {
        var active = settings.findByActiveTrueOrderBySortOrderAscIdAsc();
        if (active.isEmpty()) {
            return business.facts();
        }
        var text = new StringBuilder(business.services());
        for (var setting : active) {
            text.append('\n').append(setting.getTitle()).append(": ").append(setting.getContent());
        }
        return text.toString();
    }

    private OrganizationSetting find(long id) {
        return settings.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Configuración no encontrada."));
    }

    private static ResponseStatusException duplicated() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una entrada con ese título.");
    }

    private static OrganizationSettingResponse toResponse(OrganizationSetting setting) {
        return new OrganizationSettingResponse(setting.getId(), setting.getTitle(), setting.getContent(),
                setting.getSortOrder(), setting.isActive(), setting.getCreatedAt(), setting.getUpdatedAt());
    }
}
