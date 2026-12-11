package pe.informaticrepair.api.automation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/automation/telegram")
public class TelegramController {
    private final TelegramAssistant assistant;
    private final byte[] secret;

    public TelegramController(TelegramAssistant assistant, @Value("${app.automation.key}") String secret) {
        this.assistant = assistant;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping
    public Reply receive(@RequestHeader(name = "X-Automation-Key", required = false) String key,
                         @Valid @RequestBody Message message) {
        if (secret.length == 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (!StringUtils.hasText(key) || !MessageDigest.isEqual(secret, key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return new Reply(message.chatId(), assistant.reply(message));
    }

    public record Message(@NotNull @PositiveOrZero Long updateId, @NotNull @Positive Long chatId,
                          @NotNull @Size(max = 4096) String text) {}
    public record Reply(long chatId, String text) {}
}
