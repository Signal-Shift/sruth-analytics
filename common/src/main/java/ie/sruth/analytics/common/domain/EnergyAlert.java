package ie.sruth.analytics.common.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Energy grid alert event.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnergyAlert(
        UUID id,
        Instant timestamp,
        String region,
        AlertType type,
        AlertSeverity severity,
        String message,
        boolean active
) {
    public EnergyAlert {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(region, "region must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }
}
