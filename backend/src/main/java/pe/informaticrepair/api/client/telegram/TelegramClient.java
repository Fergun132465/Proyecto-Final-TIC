package pe.informaticrepair.api.client.telegram;

import java.util.Map;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;

/** Envía mensajes por la API de bots de Telegram. */
@Component
public class TelegramClient {
    private final RestClient http;
    private final String token;

    public TelegramClient(TelegramProperties properties) {
        this.token = properties.token();
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.connectTimeout());
        factory.setReadTimeout(properties.readTimeout());
        this.http = RestClient.builder().baseUrl(properties.baseUrl()).requestFactory(factory).build();
    }

    public boolean configured() {
        return !token.isBlank();
    }

    public SendResult send(long chatId, String text) {
        try {
            JsonNode response = http.post().uri("/bot{token}/sendMessage", token)
                    .body(Map.of("chat_id", chatId, "text", text))
                    .retrieve().body(JsonNode.class);
            return response != null && response.path("ok").asBoolean(false)
                    ? new SendResult(true, 200) : new SendResult(false, 0);
        } catch (RestClientResponseException exception) {
            return new SendResult(false, exception.getStatusCode().value());
        } catch (RestClientException exception) {
            return new SendResult(false, 0);
        }
    }

    /** Resultado del envío. {@code status} es 0 si no hubo respuesta HTTP. */
    public record SendResult(boolean delivered, int status) {}
}
