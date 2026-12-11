package pe.informaticrepair.api.organization.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear o reemplazar una entrada. {@code sortOrder} y {@code active} son opcionales. */
public record OrganizationSettingRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String content,
        @Min(0) Integer sortOrder,
        Boolean active) {
}
