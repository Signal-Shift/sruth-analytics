package ie.sruth.analytics.dashboard.application.dto;

import ie.sruth.analytics.common.domain.AlertSeverity;
import ie.sruth.analytics.common.domain.AlertType;

import java.time.Instant;
import java.util.UUID;

public record AlertDto(
        UUID id,
        Instant timestamp,
        String region,
        AlertType type,
        AlertSeverity severity,
        String message,
        boolean active
) {
}
