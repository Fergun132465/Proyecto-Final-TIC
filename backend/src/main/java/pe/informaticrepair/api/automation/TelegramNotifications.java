package pe.informaticrepair.api.automation;

import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;

@Component
public class TelegramNotifications {
    private static final Logger LOGGER = LoggerFactory.getLogger(TelegramNotifications.class);
    private final JdbcClient jdbc;
    private final RestClient http;
    private final String token;

    public TelegramNotifications(JdbcClient jdbc,
                                 @Value("${app.telegram.token}") String token) {
        this.jdbc = jdbc;
        this.token = token;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(8));
        this.http = RestClient.builder().baseUrl("https://api.telegram.org").requestFactory(factory).build();
    }

    public void enqueue(long incidentId, long chatId, String message) {
        jdbc.sql("INSERT INTO telegram_notifications (incident_id, chat_id, message) VALUES (?, ?, ?)")
                .params(incidentId, chatId, message).update();
    }

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void sendPending() {
        if (token.isBlank()) {
            return;
        }
        jdbc.sql("""
                SELECT n.id, n.chat_id, n.message, n.attempts FROM telegram_notifications n
                WHERE n.sent_at IS NULL AND n.failed_at IS NULL AND n.next_attempt_at <= CURRENT_TIMESTAMP
                  AND NOT EXISTS (
                    SELECT 1 FROM telegram_notifications older
                    WHERE older.incident_id = n.incident_id AND older.id < n.id
                      AND older.sent_at IS NULL AND older.failed_at IS NULL
                  )
                ORDER BY n.next_attempt_at, n.id LIMIT 1 FOR UPDATE OF n SKIP LOCKED
                """).query((rs, row) -> new Pending(rs.getLong("id"), rs.getLong("chat_id"),
                rs.getString("message"), rs.getInt("attempts"))).optional().ifPresent(this::deliver);
    }

    private void deliver(Pending pending) {
        try {
            JsonNode response = http.post().uri("/bot{token}/sendMessage", token)
                    .body(Map.of("chat_id", pending.chatId(), "text", pending.message()))
                    .retrieve().body(JsonNode.class);
            if (response == null || !response.path("ok").asBoolean(false)) {
                failed(pending, 0);
                return;
            }
        } catch (RestClientResponseException exception) {
            failed(pending, exception.getStatusCode().value());
            return;
        } catch (RestClientException exception) {
            failed(pending, 0);
            return;
        }
        jdbc.sql("UPDATE telegram_notifications SET sent_at = CURRENT_TIMESTAMP WHERE id = ?")
                .param(pending.id()).update();
    }

    private void failed(Pending pending, int status) {
        int attempts = pending.attempts() + 1;
        if (attempts >= 6 || status == 400 || status == 403) {
            jdbc.sql("UPDATE telegram_notifications SET failed_at = CURRENT_TIMESTAMP, attempts = ? WHERE id = ?")
                    .params(attempts, pending.id()).update();
            LOGGER.warn("Se agotó el envío de la notificación {} (HTTP {})", pending.id(), status);
            return;
        }
        jdbc.sql("""
                UPDATE telegram_notifications
                SET attempts = ?, next_attempt_at = CURRENT_TIMESTAMP + (? * INTERVAL '1 second')
                WHERE id = ?
                """).params(attempts, 30 * (1 << (attempts - 1)), pending.id()).update();
    }

    private record Pending(long id, long chatId, String message, int attempts) {}
}
