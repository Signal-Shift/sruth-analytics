package ie.sruth.analytics.ingest.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ingest")
public record IngestProperties(
        long pollIntervalMs,
        String region,
        EirGridProperties eirgrid,
        long areaDelayMs
) {
    public record EirGridProperties(String baseUrl) {
    }
}
