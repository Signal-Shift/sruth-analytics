package ie.sruth.analytics.dashboard.application;

import ie.sruth.analytics.dashboard.application.dto.AlertDto;
import ie.sruth.analytics.dashboard.application.dto.AnalyticsDto;
import ie.sruth.analytics.dashboard.application.dto.CurrentStatusDto;
import ie.sruth.analytics.dashboard.application.dto.ReadingDto;
import ie.sruth.analytics.dashboard.infrastructure.config.DashboardProperties;
import ie.sruth.analytics.dashboard.infrastructure.persistence.AlertEntity;
import ie.sruth.analytics.dashboard.infrastructure.persistence.AlertRepository;
import ie.sruth.analytics.dashboard.infrastructure.persistence.AnalyticsEntity;
import ie.sruth.analytics.dashboard.infrastructure.persistence.AnalyticsRepository;
import ie.sruth.analytics.dashboard.infrastructure.persistence.ReadingEntity;
import ie.sruth.analytics.dashboard.infrastructure.persistence.ReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class DashboardQueryService {

    private final ReadingRepository readingRepository;
    private final AnalyticsRepository analyticsRepository;
    private final AlertRepository alertRepository;
    private final DashboardProperties properties;

    public DashboardQueryService(
            final ReadingRepository readingRepository,
            final AnalyticsRepository analyticsRepository,
            final AlertRepository alertRepository,
            final DashboardProperties properties) {
        this.readingRepository = readingRepository;
        this.analyticsRepository = analyticsRepository;
        this.alertRepository = alertRepository;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public CurrentStatusDto getCurrentStatus() {
        final var latestReading = readingRepository.findLatestByRegion(properties.region())
                .map(this::toReadingDto);
        final var latestAnalytics = analyticsRepository.findLatestByRegion(properties.region())
                .map(this::toAnalyticsDto);

        return new CurrentStatusDto(
                latestReading.orElse(null),
                latestAnalytics.orElse(null),
                latestReading.isPresent()
        );
    }

    @Transactional(readOnly = true)
    public List<ReadingDto> getRecentReadings(final int hours) {
        final Instant from = Instant.now().minus(hours, ChronoUnit.HOURS);
        return readingRepository.findByRegionSince(properties.region(), from)
                .stream()
                .map(this::toReadingDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public AnalyticsDto getAnalyticsSummary() {
        return analyticsRepository.findLatestByRegion(properties.region())
                .map(this::toAnalyticsDto)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AlertDto> getActiveAlerts() {
        return alertRepository.findActiveByRegion(properties.region())
                .stream()
                .map(this::toAlertDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, java.math.BigDecimal> getLatestFuelMix() {
        return readingRepository.findLatestByRegion(properties.region())
                .map(ReadingEntity::getFuelMix)
                .filter(Objects::nonNull)
                .orElse(Map.of());
    }

    private ReadingDto toReadingDto(final ReadingEntity entity) {
        return new ReadingDto(
                entity.getTimestamp(),
                entity.getRegion(),
                entity.getDemandMw(),
                entity.getWindGenerationMw(),
                entity.getSolarGenerationMw(),
                entity.getTotalGenerationMw(),
                entity.getRenewablePercentage(),
                entity.getFuelMix()
        );
    }

    private AnalyticsDto toAnalyticsDto(final AnalyticsEntity entity) {
        return new AnalyticsDto(
                entity.getTimestamp(),
                entity.getRegion(),
                entity.getDailyAverageDemandMw(),
                entity.getPeakDemandMw(),
                entity.getRollingAverageDemandMw(),
                entity.getRenewablePercentage(),
                entity.getReadingCount()
        );
    }

    private AlertDto toAlertDto(final AlertEntity entity) {
        return new AlertDto(
                entity.getId(),
                entity.getTimestamp(),
                entity.getRegion(),
                entity.getType(),
                entity.getSeverity(),
                entity.getMessage(),
                entity.isActive()
        );
    }
}
