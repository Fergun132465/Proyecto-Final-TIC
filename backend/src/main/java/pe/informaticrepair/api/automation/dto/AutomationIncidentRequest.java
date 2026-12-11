package pe.informaticrepair.api.automation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import pe.informaticrepair.api.incident.enums.DeviceType;

/** Solicitud de reparación que n8n envía en nombre de un chat de Telegram. */
public record AutomationIncidentRequest(
        @NotNull @PositiveOrZero Long updateId,
        @NotNull @Positive Long chatId,
        @Size(max = 200) String customerFullName,
        @Size(max = 32) String phone,
        @NotNull DeviceType deviceType,
        @Size(max = 120) String deviceBrand,
        @Size(max = 120) String deviceModel,
        @NotBlank @Size(max = 4000) String description) {
}
