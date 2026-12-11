package pe.informaticrepair.api.telegram.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "telegram_notifications")
public class TelegramNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_id", nullable = false)
    private Long incidentId;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "failed_at")
    private Instant failedAt;

    protected TelegramNotification() {
    }

    public TelegramNotification(Long incidentId, Long chatId, String message) {
        this.incidentId = incidentId;
        this.chatId = chatId;
        this.message = message;
    }

    @PrePersist
    void onCreate() {
        if (nextAttemptAt == null) {
            nextAttemptAt = Instant.now();
        }
    }

    public void markSent() {
        this.sentAt = Instant.now();
    }

    /** Registra un intento fallido: reintenta con espera exponencial o lo descarta si ya no tiene sentido. */
    public void registerFailure(int httpStatus, int maxAttempts, Duration retryBaseDelay) {
        attempts++;
        if (attempts >= maxAttempts || httpStatus == 400 || httpStatus == 403) {
            failedAt = Instant.now();
            return;
        }
        nextAttemptAt = Instant.now().plus(retryBaseDelay.multipliedBy(1L << Math.min(attempts - 1, 20)));
    }

    public boolean isFailed() {
        return failedAt != null;
    }

    public Long getId() {
        return id;
    }

    public Long getIncidentId() {
        return incidentId;
    }

    public Long getChatId() {
        return chatId;
    }

    public String getMessage() {
        return message;
    }

    public int getAttempts() {
        return attempts;
    }
}
