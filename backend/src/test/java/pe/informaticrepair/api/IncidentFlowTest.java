package pe.informaticrepair.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import pe.informaticrepair.api.automation.GeminiClient;
import pe.informaticrepair.api.incident.domain.IncidentPriority;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@EnabledIfEnvironmentVariable(named = "IR_INTEGRATION_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.initial-user.email=integration@informaticrepair.test",
        "app.initial-user.name=Usuario de prueba",
        "app.initial-user.password=local-test-password",
        "app.automation.key=test-automation-secret",
        "app.gemini.key=test-gemini-key",
        "app.telegram.token=",
        "APP_COOKIE_SECURE=false"
})
class IncidentFlowTest {
    @Value("${local.server.port}")
    int port;
    @Autowired
    JsonMapper json;
    @Autowired
    JdbcClient jdbc;
    @MockitoBean
    GeminiClient gemini;

    private final HttpClient http = HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();

    @Test
    void registersOnceAndKeepsTrackingAndTechnicalNotesPrivate() throws Exception {
        when(gemini.configured()).thenReturn(true);
        when(gemini.diagnose(any(), any())).thenReturn(new GeminiClient.Diagnosis(
                "ENERGIA", IncidentPriority.ALTA, List.of("Adaptador defectuoso"), List.of("Revisar alimentación")));

        long update = ThreadLocalRandom.current().nextLong(1_000_000, Long.MAX_VALUE - 2);
        long chat = update;
        String telegram = "/api/v1/automation/telegram";
        String incidents = "/api/v1/incidents";
        String registration = "/registrar\nCliente Prueba\n999000999\nLAPTOP\nLenovo / ThinkPad\nNo carga";
        var payload = Map.of("updateId", update, "chatId", chat, "text", registration);
        var machine = Map.of("X-Automation-Key", "test-automation-secret");

        assertThat(send("GET", incidents, null, Map.of()).statusCode()).isEqualTo(401);
        assertThat(send("POST", telegram, payload, Map.of()).statusCode()).isEqualTo(401);
        var reply = readOk(send("POST", telegram, payload, machine));
        assertThat(reply.path("chatId").asLong()).isEqualTo(chat);
        String message = reply.path("text").asString();
        String code = message.substring(message.indexOf("IR-"), message.indexOf("IR-") + 31);
        assertThat(readOk(send("POST", telegram, payload, machine)).path("text").asString()).isEqualTo(message);
        assertThat(send("GET", incidents + "/" + code, null, Map.of()).statusCode()).isEqualTo(401);

        String command = "/estado " + code;
        var ownStatus = readOk(send("POST", telegram,
                Map.of("updateId", update + 1, "chatId", chat, "text", command), machine));
        assertThat(ownStatus.path("text").asString()).contains("Recibida");
        var otherStatus = readOk(send("POST", telegram,
                Map.of("updateId", update + 2, "chatId", chat + 1, "text", command), machine));
        assertThat(otherStatus.path("text").asString()).contains("No encontré").doesNotContain(code);

        var loginCsrf = csrf();
        assertThat(send("POST", "/api/v1/auth/login",
                Map.of("email", "integration@informaticrepair.test", "password", "local-test-password"),
                loginCsrf).statusCode()).isEqualTo(200);
        var page = readOk(send("GET", incidents + "?q=" + code + "&status=RECIBIDA", null, Map.of()));
        assertThat(page.path("items").size()).isEqualTo(1);
        assertThat(page.path("hasNext").asBoolean()).isFalse();

        String detailPath = incidents + "/" + code;
        var updateBody = Map.of("status", "EN_DIAGNOSTICO", "observation", "Observación interna");
        assertThat(send("PATCH", detailPath, updateBody, Map.of()).statusCode()).isEqualTo(403);
        assertThat(send("PATCH", detailPath, updateBody, csrf()).statusCode()).isEqualTo(204);
        assertThat(send("PATCH", detailPath, Map.of("observation", "Prueba complementaria"), csrf())
                .statusCode()).isEqualTo(204);

        var detail = waitForDiagnosis(detailPath);
        assertThat(detail.path("incident").path("status").asString()).isEqualTo("EN_DIAGNOSTICO");
        assertThat(detail.path("incident").path("category").asString()).isEqualTo("ENERGIA");
        assertThat(detail.path("incident").path("aiProcessingMs").isIntegralNumber()).isTrue();
        assertThat(detail.path("history").size()).isEqualTo(3);
        assertThat(detail.path("history").path(1).path("observation").asString()).isEqualTo("Observación interna");
        assertThat(detail.path("history").path(1).path("actor").asString()).isEqualTo("integration@informaticrepair.test");
        assertThat(readOk(send("GET", incidents + "/indicators", null, Map.of())).path("total").asLong())
                .isPositive();
        assertThat(jdbc.sql("SELECT message FROM telegram_notifications WHERE chat_id = ?")
                .param(chat).query(String.class).list()).singleElement().asString()
                .contains(code, "En diagnóstico").doesNotContain("Observación interna");
    }

    @Test
    void rejectsInvalidAutomationInputAndProvidesTheMenu() throws Exception {
        String path = "/api/v1/automation/telegram";
        var machine = Map.of("X-Automation-Key", "test-automation-secret");
        assertThat(send("POST", path, Map.of("updateId", 0, "chatId", -1, "text", "/menu"), machine)
                .statusCode()).isEqualTo(400);
        assertThat(readOk(send("POST", path, Map.of("updateId", 0, "chatId", 10, "text", "/start"), machine))
                .path("text").asString()).contains("/registrar", "/estado", "/servicios");
        assertThat(readOk(send("POST", path, Map.of("updateId", 1, "chatId", 10, "text", "/registrar"), machine))
                .path("text").asString()).contains("Nombre completo", "Teléfono", "Descripción");
    }

    private JsonNode waitForDiagnosis(String path) throws Exception {
        Instant deadline = Instant.now().plusSeconds(10);
        do {
            var detail = readOk(send("GET", path, null, Map.of()));
            if ("COMPLETADA".equals(detail.path("incident").path("aiState").asString())) {
                return detail;
            }
            Thread.sleep(100);
        } while (Instant.now().isBefore(deadline));
        throw new AssertionError("El worker no completó el diagnóstico");
    }

    private Map<String, String> csrf() throws Exception {
        var token = readOk(send("GET", "/api/v1/auth/csrf", null, Map.of()));
        return Map.of(token.path("headerName").asString(), token.path("token").asString());
    }

    private JsonNode readOk(HttpResponse<String> result) {
        assertThat(result.statusCode()).as(result.body()).isEqualTo(200);
        return json.readTree(result.body());
    }

    private HttpResponse<String> send(String method, String path, Object body, Map<String, String> headers)
            throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        headers.forEach(request::header);
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
