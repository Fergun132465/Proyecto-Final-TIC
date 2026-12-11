package pe.informaticrepair.api.automation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import pe.informaticrepair.api.incident.domain.DeviceType;
import pe.informaticrepair.api.incident.domain.IncidentPriority;
import tools.jackson.databind.json.JsonMapper;

class GeminiClientTest {
    @Test
    void sendsStructuredSchemaAndRedactsContactData() {
        var json = JsonMapper.builder().build();
        var builder = RestClient.builder().baseUrl("https://gemini.test");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new GeminiClient(builder.build(), json, "key-for-test", "fixture-model");

        String diagnosis = """
                {"category":"ENERGIA","priority":"ALTA","causes":["Adaptador"],
                 "recommendations":["Revisar alimentación"]}
                """;
        String fixture = """
                {"candidates":[{"content":{"parts":[{"thought":true,"text":"ignorar"},{"text":%s}]}}]}
                """.formatted(json.writeValueAsString(diagnosis));
        server.expect(requestTo("https://gemini.test/v1beta/models/fixture-model:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "key-for-test"))
                .andExpect(jsonPath("$.generationConfig.responseMimeType").value("application/json"))
                .andExpect(jsonPath("$.generationConfig.responseJsonSchema.properties.category.enum[0]").value("ENERGIA"))
                .andExpect(jsonPath("$.contents[0].parts[0].text")
                        .value("Equipo: LAPTOP\nSíntomas: No prende. Contacto: [correo] [número]"))
                .andRespond(withSuccess(fixture, MediaType.APPLICATION_JSON));

        var result = client.diagnose(DeviceType.LAPTOP, "No prende. Contacto: ejemplo@test.com +51 900 000 123");
        assertThat(result.category()).isEqualTo("ENERGIA");
        assertThat(result.priority()).isEqualTo(IncidentPriority.ALTA);
        assertThat(result.causes()).containsExactly("Adaptador");
        assertThat(result.recommendations()).containsExactly("Revisar alimentación");
        server.verify();
    }
}
