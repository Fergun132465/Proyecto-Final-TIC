package pe.informaticrepair.api.customer.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.informaticrepair.api.customer.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByTelegramChatId(Long telegramChatId);

    /** Inserta el cliente o devuelve el existente, de forma atómica ante solicitudes concurrentes. */
    @Query(value = """
            INSERT INTO customers (full_name, telegram_chat_id, phone)
            VALUES (:fullName, :chatId, :phone)
            ON CONFLICT (telegram_chat_id)
            DO UPDATE SET telegram_chat_id = EXCLUDED.telegram_chat_id
            RETURNING id
            """, nativeQuery = true)
    Long upsertByTelegramChatId(@Param("fullName") String fullName, @Param("chatId") long chatId,
                                @Param("phone") String phone);
}
