package ie.sruth.analytics.alert.infrastructure.persistence;

import ie.sruth.analytics.common.domain.AlertSeverity;
import ie.sruth.analytics.common.domain.AlertType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "energy_alerts")
public class EnergyAlertEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false, length = 10)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AlertType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertSeverity severity;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EnergyAlertEntity() {
    }

    public EnergyAlertEntity(
            final UUID id,
            final Instant timestamp,
            final String region,
            final AlertType type,
            final AlertSeverity severity,
            final String message) {
        this.id = id;
        this.timestamp = timestamp;
        this.region = region;
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.active = true;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getRegion() {
        return region;
    }

    public AlertType getType() {
        return type;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public boolean isActive() {
        return active;
    }

    public void resolve() {
        this.active = false;
        this.resolvedAt = Instant.now();
    }
}
