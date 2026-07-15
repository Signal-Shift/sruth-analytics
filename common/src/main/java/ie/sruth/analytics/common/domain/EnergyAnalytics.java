package ie.sruth.analytics.common.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Computed analytics snapshot derived from energy readings.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnergyAnalytics(
        Instant timestamp,
        String region,
        BigDecimal dailyAverageDemandMw,
        BigDecimal peakDemandMw,
        BigDecimal rollingAverageDemandMw,
        BigDecimal renewablePercentage,
        int readingCount
) {
    public EnergyAnalytics {
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(region, "region must not be null");
    }
}
