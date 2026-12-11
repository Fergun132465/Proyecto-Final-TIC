package pe.informaticrepair.api.automation.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

/** Exige la clave {@code X-Automation-Key} en cada llamada de n8n a {@code /api/v1/automation/**}. */
@Component
public class AutomationKeyInterceptor implements HandlerInterceptor {
    private final byte[] secret;

    public AutomationKeyInterceptor(@Value("${app.automation.key}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (secret.length == 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        String key = request.getHeader("X-Automation-Key");
        if (!StringUtils.hasText(key) || !MessageDigest.isEqual(secret, key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return true;
    }
}
