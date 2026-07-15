package ie.sruth.analytics.alert.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "alert")
public record AlertProperties(
        String region,
        BigDecimal renewableThreshold,
        BigDecimal demandThreshold,
        BigDecimal spikePercent
) {
}
