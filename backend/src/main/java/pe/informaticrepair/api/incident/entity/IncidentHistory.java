package pe.informaticrepair.api.incident.entity;

import jakarta.persistence.Column;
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
import jakarta.persistence.Table;
import java.time.Instant;
import pe.informaticrepair.api.auth.entity.AppUser;
import pe.informaticrepair.api.incident.enums.IncidentStatus;

@Entity
@Table(name = "incident_history")
public class IncidentHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 40)
    private IncidentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 40)
    private IncidentStatus newStatus;

    @Column(columnDefinition = "text")
    private String observation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected IncidentHistory() {
    }

    public IncidentHistory(Incident incident, AppUser user, IncidentStatus previousStatus,
                           IncidentStatus newStatus, String observation) {
        this.incident = incident;
        this.user = user;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.observation = observation;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Incident getIncident() {
        return incident;
    }

    public AppUser getUser() {
        return user;
    }

    public IncidentStatus getPreviousStatus() {
        return previousStatus;
    }

    public IncidentStatus getNewStatus() {
        return newStatus;
    }

    public String getObservation() {
        return observation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
