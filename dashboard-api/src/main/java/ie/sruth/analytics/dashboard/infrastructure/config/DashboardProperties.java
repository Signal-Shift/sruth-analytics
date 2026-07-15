package ie.sruth.analytics.dashboard.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dashboard")
public record DashboardProperties(
        String region,
        String corsOrigins
) {
}
