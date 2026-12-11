package pe.informaticrepair.api.incident.infrastructure;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Long> findIdByTelegramChatId(long telegramChatId) {
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM customers WHERE telegram_chat_id = ?",
                (resultSet, rowNumber) -> resultSet.getLong("id"),
                telegramChatId);
        return ids.stream().findFirst();
    }

    public long insertOrFindByTelegramChatId(String fullName, long telegramChatId, String phone) {
        Long id = jdbcTemplate.queryForObject("""
                INSERT INTO customers (full_name, telegram_chat_id, phone)
                VALUES (?, ?, ?)
                ON CONFLICT (telegram_chat_id)
                DO UPDATE SET telegram_chat_id = EXCLUDED.telegram_chat_id
                RETURNING id
                """, Long.class, fullName, telegramChatId, phone);
        if (id == null) {
            throw new IllegalStateException("PostgreSQL no devolvió el identificador del cliente.");
        }
        return id;
    }
}
