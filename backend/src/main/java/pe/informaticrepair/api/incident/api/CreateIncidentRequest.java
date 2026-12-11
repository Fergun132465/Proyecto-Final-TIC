package pe.informaticrepair.api.incident.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pe.informaticrepair.api.incident.domain.DeviceType;

public record CreateIncidentRequest(
        @NotNull @Positive Long telegramChatId,
        @Size(max = 200) String customerFullName,
        @Size(max = 32) String phone,
        @NotNull DeviceType deviceType,
        @Size(max = 120) String deviceBrand,
        @Size(max = 120) String deviceModel,
        @NotBlank @Size(max = 4000) String description) {
}
