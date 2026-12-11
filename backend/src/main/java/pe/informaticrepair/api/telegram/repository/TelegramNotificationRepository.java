package pe.informaticrepair.api.telegram.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.informaticrepair.api.telegram.entity.TelegramNotification;

public interface TelegramNotificationRepository extends JpaRepository<TelegramNotification, Long> {

    /**
     * Siguiente notificación vencida. Respeta el orden por incidencia (no envía una si hay otra anterior
     * pendiente) y toma la fila con {@code SKIP LOCKED} para que varias instancias no la repitan.
     */
    @Query(value = """
            SELECT n.* FROM telegram_notifications n
            WHERE n.sent_at IS NULL AND n.failed_at IS NULL AND n.next_attempt_at <= CURRENT_TIMESTAMP
              AND NOT EXISTS (
                SELECT 1 FROM telegram_notifications older
                WHERE older.incident_id = n.incident_id AND older.id < n.id
                  AND older.sent_at IS NULL AND older.failed_at IS NULL
              )
            ORDER BY n.next_attempt_at, n.id LIMIT 1 FOR UPDATE OF n SKIP LOCKED
            """, nativeQuery = true)
    Optional<TelegramNotification> findNextDue();
}
