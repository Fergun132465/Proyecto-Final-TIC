package pe.informaticrepair.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@EnabledIfEnvironmentVariable(named = "IR_INTEGRATION_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.initial-user.email=integration@informaticrepair.test",
        "app.initial-user.name=Usuario de prueba",
        "app.initial-user.password=local-test-password",
        "app.automation.key=test-automation-secret",
        "app.telegram.token=",
        "APP_COOKIE_SECURE=false"
})
class IncidentFlowTest {
    private static final String INCIDENTS = "/api/v1/incidents";
    private static final String AUTOMATION = "/api/v1/automation";
    private static final Map<String, String> MACHINE = Map.of("X-Automation-Key", "test-automation-secret");

    @Value("${local.server.port}")
    int port;
    @Autowired
    JsonMapper json;
    @Autowired
    JdbcClient jdbc;

    private final HttpClient http = HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();

    @Test
    void registersOnceAndKeepsTrackingAndTechnicalNotesPrivate() throws Exception {
        long update = randomId();
        long chat = update;
        var payload = registration(update, chat);

        assertThat(send("GET", INCIDENTS, null, Map.of()).statusCode()).isEqualTo(401);
        assertThat(send("POST", AUTOMATION + "/incidents", payload, Map.of()).statusCode()).isEqualTo(401);
        assertThat(send("POST", AUTOMATION + "/incidents", payload, Map.of("X-Automation-Key", "otra"))
                .statusCode()).isEqualTo(401);

        var registered = readOk(send("POST", AUTOMATION + "/incidents", payload, MACHINE));
        String code = registered.path("trackingCode").asString();
        assertThat(code).matches("IR-[A-F0-9]{28}");
        assertThat(registered.path("estado").asString()).isEqualTo("Registrada, falta entregar el equipo");
        assertThat(readOk(send("POST", AUTOMATION + "/incidents", payload, MACHINE)).path("trackingCode")
                .asString()).as("el mismo updateId no duplica la solicitud").isEqualTo(code);
        assertThat(send("GET", INCIDENTS + "/" + code, null, Map.of()).statusCode()).isEqualTo(401);

        var own = readOk(send("GET", AUTOMATION + "/customers/" + chat + "/incidents", null, MACHINE));
        assertThat(own.size()).isEqualTo(1);
        assertThat(own.path(0).path("trackingCode").asString()).isEqualTo(code);
        assertThat(own.path(0).path("estado").asString()).isEqualTo("Registrada, falta entregar el equipo");
        assertThat(own.path(0).path("resuelta").asBoolean()).isFalse();
        assertThat(own.path(0).path("equipo").asString()).contains("laptop", "Lenovo");
        assertThat(readOk(send("GET", AUTOMATION + "/customers/" + (chat + 1) + "/incidents", null, MACHINE)).size())
                .as("otro chat no ve la solicitud").isZero();

        login();
        var page = readOk(send("GET", INCIDENTS + "?q=" + code + "&status=REGISTRADA", null, Map.of()));
        assertThat(page.path("items").size()).isEqualTo(1);
        assertThat(page.path("hasNext").asBoolean()).isFalse();
        assertThat(readOk(send("GET", INCIDENTS + "?q=" + code, null, Map.of())).path("items").size()).isEqualTo(1);
        assertThat(readOk(send("GET", INCIDENTS, null, Map.of())).path("items").size()).isPositive();

        claimUntil(code);
        var bad = send("POST", AUTOMATION + "/incidents/" + code + "/diagnosis",
                diagnosis("MAGIA"), MACHINE);
        assertThat(bad.statusCode()).isEqualTo(400);
        assertThat(bad.body()).contains("category");
        assertThat(send("POST", AUTOMATION + "/incidents/" + code + "/diagnosis", diagnosis("ENERGIA"), MACHINE)
                .statusCode()).isEqualTo(204);
        assertThat(send("POST", AUTOMATION + "/incidents/" + code + "/diagnosis", diagnosis("ENERGIA"), MACHINE)
                .statusCode()).as("un diagnóstico cerrado no se reescribe").isEqualTo(409);

        String detailPath = INCIDENTS + "/" + code;
        var updateBody = Map.of("status", "EN_DIAGNOSTICO", "observation", "Observación interna");
        assertThat(send("PATCH", detailPath, updateBody, Map.of()).statusCode()).isEqualTo(403);
        assertThat(send("PATCH", detailPath, updateBody, csrf()).statusCode()).isEqualTo(204);
        assertThat(send("PATCH", detailPath, Map.of("observation", "Prueba complementaria"), csrf())
                .statusCode()).isEqualTo(204);
        assertThat(send("PATCH", detailPath, Map.of("status", "LISTA_PARA_ENTREGA"), csrf())
                .statusCode()).isEqualTo(204);

        var detail = readOk(send("GET", detailPath, null, Map.of()));
        assertThat(detail.path("incident").path("status").asString()).isEqualTo("LISTA_PARA_ENTREGA");
        assertThat(detail.path("incident").path("category").asString()).isEqualTo("ENERGIA");
        assertThat(detail.path("incident").path("aiState").asString()).isEqualTo("COMPLETADA");
        assertThat(detail.path("incident").path("aiProcessingMs").isIntegralNumber()).isTrue();
        assertThat(detail.path("history").size()).isEqualTo(4);
        assertThat(detail.path("history").path(2).path("observation").asString()).isEqualTo("Observación interna");
        assertThat(detail.path("history").path(2).path("actor").asString()).isEqualTo("integration@informaticrepair.test");
        assertThat(readOk(send("GET", INCIDENTS + "/indicators", null, Map.of())).path("total").asLong())
                .isPositive();
        var activity = readOk(send("GET", INCIDENTS + "/activity?limit=5", null, Map.of()));
        assertThat(activity.size()).isBetween(1, 5);
        assertThat(activity.path(0).path("trackingCode").asString()).isEqualTo(code);
        assertThat(activity.path(0).path("customerFullName").asString()).isEqualTo("Cliente Prueba");
        assertThat(activity.path(0).path("newStatus").asString()).isEqualTo("LISTA_PARA_ENTREGA");
        assertThat(send("GET", INCIDENTS + "/activity?limit=500", null, Map.of()).statusCode()).isGreaterThanOrEqualTo(400);

        var resolved = readOk(send("GET", AUTOMATION + "/customers/" + chat + "/incidents", null, MACHINE));
        assertThat(resolved.path(0).path("resuelta").asBoolean()).isTrue();
        List<String> notices = jdbc.sql("SELECT message FROM telegram_notifications WHERE chat_id = ? ORDER BY id")
                .param(chat).query(String.class).list();
        assertThat(notices).hasSize(2);
        assertThat(notices.get(0)).contains(code, "En diagnóstico").doesNotContain("Observación interna");
        assertThat(notices.get(1)).contains(code, "listo para entrega");
    }

    @Test
    void rejectsInvalidAutomationInputWithAReadableError() throws Exception {
        var invalid = send("POST", AUTOMATION + "/incidents",
                Map.of("updateId", 0, "chatId", -1, "deviceType", "LAPTOP", "description", "No enciende"), MACHINE);
        assertThat(invalid.statusCode()).isEqualTo(400);
        assertThat(invalid.body()).contains("chatId");

        var unknownType = send("POST", AUTOMATION + "/incidents",
                Map.of("updateId", 0, "chatId", 5, "deviceType", "TOSTADORA", "description", "No enciende"), MACHINE);
        assertThat(unknownType.statusCode()).isEqualTo(400);

        var noContact = send("POST", AUTOMATION + "/incidents",
                Map.of("updateId", randomId(), "chatId", randomId(), "deviceType", "LAPTOP",
                        "description", "No enciende"), MACHINE);
        assertThat(noContact.statusCode()).isEqualTo(400);
        assertThat(noContact.body()).contains("nombre y teléfono");

        var facts = readOk(send("GET", AUTOMATION + "/facts", null, MACHINE));
        assertThat(facts.path("businessName").asString()).isEqualTo("InformaticRepair");
        assertThat(facts.path("facts").asString()).contains("reparación");
    }

    @Test
    void managesOrganizationSettingsAndTheBotReadsThem() throws Exception {
        String base = "/api/v1/organization-settings";
        assertThat(send("GET", base, null, Map.of()).statusCode()).isEqualTo(401);
        login();

        var created = send("POST", base,
                Map.of("title", "Horarios", "content", "Lunes a viernes de 9:00 a 18:00", "sortOrder", 1), csrf());
        assertThat(created.statusCode()).as(created.body()).isEqualTo(201);
        long id = json.readTree(created.body()).path("id").asLong();
        assertThat(send("POST", base, Map.of("title", "horarios", "content", "otro"), csrf()).statusCode())
                .isEqualTo(409);
        assertThat(send("POST", base, Map.of("title", " ", "content", "otro"), csrf()).statusCode())
                .isEqualTo(400);
        assertThat(readOk(send("GET", base, null, Map.of())).size()).isPositive();

        assertThat(readOk(send("GET", AUTOMATION + "/facts", null, MACHINE)).path("facts").asString())
                .contains("Horarios: Lunes a viernes de 9:00 a 18:00");

        var hidden = Map.of("title", "Horarios", "content", "Lunes a viernes de 9:00 a 18:00", "active", false);
        assertThat(readOk(send("PUT", base + "/" + id, hidden, csrf())).path("active").asBoolean()).isFalse();
        assertThat(readOk(send("GET", AUTOMATION + "/facts", null, MACHINE)).path("facts").asString())
                .doesNotContain("Horarios: Lunes");

        assertThat(send("DELETE", base + "/" + id, null, csrf()).statusCode()).isEqualTo(204);
        assertThat(send("GET", base + "/" + id, null, Map.of()).statusCode()).isEqualTo(404);
    }

    @Test
    void pushesIncidentChangesToTheLivePanel() throws Exception {
        String stream = INCIDENTS + "/stream";
        assertThat(send("GET", stream, null, Map.of()).statusCode()).isEqualTo(401);
        login();

        var lines = new LinkedBlockingQueue<String>();
        var open = http.sendAsync(HttpRequest.newBuilder(URI.create("http://localhost:" + port + stream))
                        .header("Accept", "text/event-stream").GET().build(),
                HttpResponse.BodyHandlers.ofLines());
        var body = new AtomicReference<Stream<String>>();
        var reader = open.thenAcceptAsync(response -> {
            body.set(response.body());
            assertThat(response.statusCode()).isEqualTo(200);
            response.body().forEach(lines::add);
        });
        assertThat(lines.poll(5, TimeUnit.SECONDS)).isEqualTo("event:connected");

        long update = randomId();
        String code = readOk(send("POST", AUTOMATION + "/incidents", registration(update, update), MACHINE))
                .path("trackingCode").asString();

        String data = null;
        for (int i = 0; i < 6 && data == null; i++) {
            String line = lines.poll(5, TimeUnit.SECONDS);
            if (line != null && line.startsWith("data:") && line.contains(code)) {
                data = line;
            }
        }
        assertThat(data).as("evento SSE de la incidencia nueva").contains("\"CREATED\"").contains(code);

        claimUntil(code);
        assertThat(send("POST", AUTOMATION + "/incidents/" + code + "/diagnosis/failure", null, MACHINE)
                .statusCode()).isEqualTo(204);
        String diagnosed = null;
        for (int i = 0; i < 6 && diagnosed == null; i++) {
            String line = lines.poll(5, TimeUnit.SECONDS);
            if (line != null && line.startsWith("data:") && line.contains(code) && line.contains("DIAGNOSED")) {
                diagnosed = line;
            }
        }
        assertThat(diagnosed).as("evento SSE al cerrar el diagnóstico").isNotNull();
        body.get().close();
        reader.cancel(true);
    }

    /** Reclama diagnósticos pendientes hasta llegar al de {@code code}; cierra los ajenos para no dejar basura. */
    private void claimUntil(String code) throws Exception {
        for (int i = 0; i < 20; i++) {
            var claim = send("POST", AUTOMATION + "/diagnoses/claim", null, MACHINE);
            assertThat(claim.statusCode()).as("debe haber un diagnóstico pendiente").isEqualTo(200);
            JsonNode job = json.readTree(claim.body());
            if (code.equals(job.path("trackingCode").asString())) {
                assertThat(job.path("deviceType").asString()).isEqualTo("LAPTOP");
                assertThat(job.path("description").asString()).isNotBlank();
                return;
            }
            send("POST", AUTOMATION + "/incidents/" + job.path("trackingCode").asString() + "/diagnosis/failure",
                    null, MACHINE);
        }
        throw new AssertionError("No se entregó el diagnóstico de " + code);
    }

    private static Map<String, Object> registration(long update, long chat) {
        return Map.of("updateId", update, "chatId", chat, "customerFullName", "Cliente Prueba",
                "phone", "999000999", "deviceType", "LAPTOP", "deviceBrand", "Lenovo",
                "deviceModel", "ThinkPad", "description", "No carga");
    }

    private static Map<String, Object> diagnosis(String category) {
        return Map.of("category", category, "priority", "ALTA", "causes", List.of("Adaptador defectuoso"),
                "recommendations", List.of("Revisar alimentación"));
    }

    private static long randomId() {
        return ThreadLocalRandom.current().nextLong(1_000_000, Long.MAX_VALUE - 2);
    }

    private void login() throws Exception {
        assertThat(send("POST", "/api/v1/auth/login",
                Map.of("email", "integration@informaticrepair.test", "password", "local-test-password"),
                csrf()).statusCode()).isEqualTo(200);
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
