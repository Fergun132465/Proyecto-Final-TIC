package pe.informaticrepair.api.auth.infrastructure;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcClient jdbc;

    public UserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<UserRecord> findByEmail(String email) {
        return jdbc.sql("SELECT email, password_hash FROM users WHERE lower(email) = lower(:email)")
                .param("email", email)
                .query((rs, rowNum) -> new UserRecord(rs.getString("email"), rs.getString("password_hash")))
                .optional();
    }

    public boolean existsByEmail(String email) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM users WHERE lower(email) = lower(:email))")
                .param("email", email)
                .query(Boolean.class)
                .single();
    }

    public void create(String fullName, String email, String passwordHash) {
        jdbc.sql("INSERT INTO users (full_name, email, password_hash) VALUES (:name, :email, :hash)")
                .param("name", fullName)
                .param("email", email)
                .param("hash", passwordHash)
                .update();
    }

    public record UserRecord(String email, String passwordHash) {}
}
