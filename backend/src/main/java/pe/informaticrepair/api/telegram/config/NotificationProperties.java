package pe.informaticrepair.api.telegram.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Reintentos de las notificaciones ({@code app.notifications.*}). */
@ConfigurationProperties(prefix = "app.notifications")
public record NotificationProperties(
        @DefaultValue("6") int maxAttempts,
        @DefaultValue("30s") Duration retryBaseDelay) {
}
