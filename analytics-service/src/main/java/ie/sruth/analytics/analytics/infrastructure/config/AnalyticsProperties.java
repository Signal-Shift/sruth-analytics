package ie.sruth.analytics.analytics.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "analytics")
public record AnalyticsProperties(
        String region,
        int rollingWindow
) {
}
