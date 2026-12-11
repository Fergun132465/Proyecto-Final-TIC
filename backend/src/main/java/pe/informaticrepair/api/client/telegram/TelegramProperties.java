package pe.informaticrepair.api.client.telegram;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Configuración del bot ({@code app.telegram.*}, alimentada por las variables {@code TELEGRAM_*}). */
@ConfigurationProperties(prefix = "app.telegram")
public record TelegramProperties(
        @DefaultValue("") String token,
        @DefaultValue("https://api.telegram.org") String baseUrl,
        @DefaultValue("3s") Duration connectTimeout,
        @DefaultValue("8s") Duration readTimeout) {
}
