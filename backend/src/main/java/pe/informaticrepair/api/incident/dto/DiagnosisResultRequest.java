package pe.informaticrepair.api.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import pe.informaticrepair.api.incident.enums.IncidentPriority;

public record DiagnosisResultRequest(
        @NotBlank @Pattern(regexp = "ENERGIA|RENDIMIENTO|PANTALLA|ALMACENAMIENTO|SOFTWARE|CONECTIVIDAD|IMPRESION|OTRA",
                message = "debe ser ENERGIA, RENDIMIENTO, PANTALLA, ALMACENAMIENTO, SOFTWARE, CONECTIVIDAD, IMPRESION u OTRA")
        String category,
        @NotNull IncidentPriority priority,
        @NotNull @Size(max = 4) List<@NotBlank @Size(max = 500) String> causes,
        @NotNull @Size(max = 4) List<@NotBlank @Size(max = 500) String> recommendations) {
}
