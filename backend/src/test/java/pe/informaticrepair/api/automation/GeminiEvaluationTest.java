package pe.informaticrepair.api.automation;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import pe.informaticrepair.api.incident.domain.DeviceType;
import tools.jackson.databind.json.JsonMapper;

@EnabledIfEnvironmentVariable(named = "IR_GEMINI_EVALUATION", matches = "true")
class GeminiEvaluationTest {
    @Test
    void measuresClassificationOnSyntheticCases() {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Configura GEMINI_API_KEY para la evaluación real.");
        }
        String model = System.getenv().getOrDefault("GEMINI_MODEL", "gemini-3.5-flash-lite");
        var gemini = new GeminiClient(JsonMapper.builder().build(), key, model);
        List<Example> cases = List.of(
                new Example(DeviceType.LAPTOP, "No enciende ni se ilumina el indicador de carga.", "ENERGIA"),
                new Example(DeviceType.LAPTOP, "La pantalla interna tiene líneas permanentes y un monitor externo se ve bien.", "PANTALLA"),
                new Example(DeviceType.IMPRESORA, "El papel se atasca al pasar por los rodillos durante la impresión.", "IMPRESION"),
                new Example(DeviceType.COMPUTADORA, "No detecta redes Wi-Fi, pero la conexión por cable funciona.", "CONECTIVIDAD"),
                new Example(DeviceType.COMPUTADORA, "El sistema detecta errores SMART y el disco duro deja de aparecer.", "ALMACENAMIENTO"),
                new Example(DeviceType.COMPUTADORA, "Un programa se cierra con un error tras su última actualización.", "SOFTWARE"),
                new Example(DeviceType.LAPTOP, "Arranca y funciona, pero está muy lenta con cualquier aplicación.", "RENDIMIENTO")
        );
        int matches = 0;
        long millis = 0;
        System.out.println("equipo,categoria_esperada,categoria_obtenida,latencia_ms");
        for (Example example : cases) {
            long started = System.nanoTime();
            var result = gemini.diagnose(example.type(), example.symptoms());
            long elapsed = Duration.ofNanos(System.nanoTime() - started).toMillis();
            millis += elapsed;
            if (example.category().equals(result.category())) {
                matches++;
            }
            System.out.printf("%s,%s,%s,%d%n", example.type(), example.category(), result.category(), elapsed);
        }
        System.out.printf("Exactitud: %d/%d (%.1f%%). Latencia media: %.0f ms.%n",
                matches, cases.size(), 100.0 * matches / cases.size(), (double) millis / cases.size());
    }

    private record Example(DeviceType type, String symptoms, String category) {}
}
