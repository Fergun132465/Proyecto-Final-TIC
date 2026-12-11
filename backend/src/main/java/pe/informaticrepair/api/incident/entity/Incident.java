package pe.informaticrepair.api.incident.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import org.hibernate.annotations.ColumnTransformer;
import pe.informaticrepair.api.customer.entity.Customer;
import pe.informaticrepair.api.incident.enums.AiState;
import pe.informaticrepair.api.incident.enums.DeviceType;
import pe.informaticrepair.api.incident.enums.IncidentPriority;
import pe.informaticrepair.api.incident.enums.IncidentStatus;

@Entity
@Table(name = "incidents")
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 32)
    private String trackingCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false, length = 80)
    private DeviceType deviceType;

    @Column(name = "device_brand", length = 120)
    private String deviceBrand;

    @Column(name = "device_model", length = 120)
    private String deviceModel;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(length = 120)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private IncidentPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private IncidentStatus status = IncidentStatus.REGISTRADA;

    @Convert(converter = StringListConverter.class)
    @ColumnTransformer(write = "CAST(? AS jsonb)")
    @Column(name = "ai_possible_causes", columnDefinition = "jsonb")
    private List<String> aiPossibleCauses;

    @Convert(converter = StringListConverter.class)
    @ColumnTransformer(write = "CAST(? AS jsonb)")
    @Column(name = "ai_recommendations", columnDefinition = "jsonb")
    private List<String> aiRecommendations;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_state", nullable = false, length = 20)
    private AiState aiState = AiState.NO_CONFIGURADA;

    @Column(name = "ai_processing_ms")
    private Long aiProcessingMs;

    @Column(name = "ai_claimed_at")
    private Instant aiClaimedAt;

    @Column(name = "telegram_update_id", unique = true)
    private Long telegramUpdateId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Incident() {
    }

    public Incident(Customer customer, String trackingCode, DeviceType deviceType, String deviceBrand,
                    String deviceModel, String description, Long telegramUpdateId) {
        this.customer = customer;
        this.trackingCode = trackingCode;
        this.deviceType = deviceType;
        this.deviceBrand = deviceBrand;
        this.deviceModel = deviceModel;
        this.description = description;
        this.telegramUpdateId = telegramUpdateId;
        this.aiState = AiState.PENDIENTE;
        // Por Telegram el equipo aún no llegó; si lo registra el personal, ya lo tiene en mano.
        this.status = telegramUpdateId == null ? IncidentStatus.RECIBIDA : IncidentStatus.REGISTRADA;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void changeStatus(IncidentStatus next) {
        this.status = next;
    }

    /** El agente de IA toma la incidencia; mientras tanto nadie más la recibe. */
    public void claimDiagnosis() {
        this.aiState = AiState.PROCESANDO;
        this.aiClaimedAt = Instant.now();
    }

    public boolean isDiagnosisOpen() {
        return aiState == AiState.PENDIENTE || aiState == AiState.PROCESANDO;
    }

    /** Milisegundos desde que se reclamó, o 0 si nunca se reclamó. */
    public long diagnosisElapsedMillis() {
        return aiClaimedAt == null ? 0 : Math.max(0, Instant.now().toEpochMilli() - aiClaimedAt.toEpochMilli());
    }

    public void completeDiagnosis(String category, IncidentPriority priority, List<String> causes,
                                  List<String> recommendations, long millis) {
        this.category = category;
        this.priority = priority;
        this.aiPossibleCauses = causes;
        this.aiRecommendations = recommendations;
        this.aiState = AiState.COMPLETADA;
        this.aiProcessingMs = millis;
    }

    public void failDiagnosis(long millis) {
        this.aiState = AiState.FALLIDA;
        this.aiProcessingMs = millis;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public String getDeviceBrand() {
        return deviceBrand;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public List<String> getAiPossibleCauses() {
        return aiPossibleCauses;
    }

    public List<String> getAiRecommendations() {
        return aiRecommendations;
    }

    public AiState getAiState() {
        return aiState;
    }

    public Long getAiProcessingMs() {
        return aiProcessingMs;
    }

    public Long getTelegramUpdateId() {
        return telegramUpdateId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
