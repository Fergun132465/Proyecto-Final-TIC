package pe.informaticrepair.api.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import pe.informaticrepair.api.auth.service.UserService;

/** Crea el usuario inicial del panel con los datos de {@code .env} si todavía no existe. */
@Component
public class InitialUserInitializer implements ApplicationRunner {
    private final UserService users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String name;
    private final String password;

    public InitialUserInitializer(UserService users, PasswordEncoder passwordEncoder,
            @Value("${app.initial-user.email:}") String email,
            @Value("${app.initial-user.name:}") String name,
            @Value("${app.initial-user.password:}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.name = name;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean configured = StringUtils.hasText(email)
                && StringUtils.hasText(name) && StringUtils.hasText(password);
        if (!configured) {
            throw new IllegalStateException("Configura APP_INITIAL_USER_EMAIL, APP_INITIAL_USER_NAME y APP_INITIAL_USER_PASSWORD en .env.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!users.existsByEmail(normalizedEmail)) {
            users.create(name.trim(), normalizedEmail, passwordEncoder.encode(password));
        }
    }
}
