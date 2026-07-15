package ie.sruth.analytics.dashboard.application.dto;

public record CurrentStatusDto(
        ReadingDto latestReading,
        AnalyticsDto latestAnalytics,
        boolean dataAvailable
) {
}
