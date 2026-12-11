package pe.informaticrepair.api.organization.service;

import java.util.List;
import pe.informaticrepair.api.organization.dto.OrganizationSettingRequest;
import pe.informaticrepair.api.organization.dto.OrganizationSettingResponse;

public interface OrganizationSettingService {

    List<OrganizationSettingResponse> list(boolean onlyActive);

    OrganizationSettingResponse get(long id);

    OrganizationSettingResponse create(OrganizationSettingRequest request);

    OrganizationSettingResponse update(long id, OrganizationSettingRequest request);

    void delete(long id);

    /**
     * Texto con los datos operativos que el asistente puede usar para responder: la descripción de servicios
     * más las entradas activas de la tabla. Sin entradas, usa {@code BUSINESS_FAQ} como respaldo.
     */
    String facts();
}
