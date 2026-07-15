package ie.sruth.analytics.common.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Normalised energy grid reading from EirGrid data sources.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EnergyReading(
        Instant timestamp,
        String region,
        BigDecimal demandMw,
        BigDecimal windGenerationMw,
        BigDecimal solarGenerationMw,
        BigDecimal totalGenerationMw,
        BigDecimal renewablePercentage,
        Map<String, BigDecimal> fuelMix
) {
    public EnergyReading {
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(region, "region must not be null");
        fuelMix = fuelMix == null ? Map.of() : Map.copyOf(fuelMix);
    }
}
