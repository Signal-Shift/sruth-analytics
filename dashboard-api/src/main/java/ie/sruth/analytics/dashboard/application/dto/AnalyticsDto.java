package ie.sruth.analytics.dashboard.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AnalyticsDto(
        Instant timestamp,
        String region,
        BigDecimal dailyAverageDemandMw,
        BigDecimal peakDemandMw,
        BigDecimal rollingAverageDemandMw,
        BigDecimal renewablePercentage,
        int readingCount
) {
}
