package ie.sruth.analytics.dashboard.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record ReadingDto(
        Instant timestamp,
        String region,
        BigDecimal demandMw,
        BigDecimal windGenerationMw,
        BigDecimal solarGenerationMw,
        BigDecimal totalGenerationMw,
        BigDecimal renewablePercentage,
        Map<String, BigDecimal> fuelMix
) {
}
