package ie.sruth.analytics.analytics.application;

import ie.sruth.analytics.analytics.domain.AnalyticsCalculator;
import ie.sruth.analytics.analytics.infrastructure.config.AnalyticsProperties;
import ie.sruth.analytics.analytics.infrastructure.persistence.EnergyAnalyticsEntity;
import ie.sruth.analytics.analytics.infrastructure.persistence.EnergyAnalyticsRepository;
import ie.sruth.analytics.analytics.infrastructure.persistence.EnergyReadingEntity;
import ie.sruth.analytics.analytics.infrastructure.persistence.EnergyReadingRepository;
import ie.sruth.analytics.analytics.infrastructure.persistence.EntityMapper;
import ie.sruth.analytics.common.domain.EnergyAnalytics;
import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class ProcessReadingUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessReadingUseCase.class);

    private final EnergyReadingRepository readingRepository;
    private final EnergyAnalyticsRepository analyticsRepository;
    private final AnalyticsCalculator calculator;
    private final KafkaTemplate<String, EnergyAnalytics> analyticsKafkaTemplate;
    private final AnalyticsProperties properties;

    public ProcessReadingUseCase(
            final EnergyReadingRepository readingRepository,
            final EnergyAnalyticsRepository analyticsRepository,
            final AnalyticsCalculator calculator,
            final KafkaTemplate<String, EnergyAnalytics> analyticsKafkaTemplate,
            final AnalyticsProperties properties) {
        this.readingRepository = readingRepository;
        this.analyticsRepository = analyticsRepository;
        this.calculator = calculator;
        this.analyticsKafkaTemplate = analyticsKafkaTemplate;
        this.properties = properties;
    }

    @Transactional
    public void execute(final EnergyReading reading) {
        if (readingRepository.existsByRegionAndTimestamp(reading.region(), reading.timestamp())) {
            log.debug("Skipping duplicate reading at {}", reading.timestamp());
            return;
        }

        readingRepository.save(EntityMapper.toEntity(reading));

        final Instant startOfDay = reading.timestamp()
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        final List<EnergyReading> todayReadings = readingRepository
                .findByRegionSince(reading.region(), startOfDay)
                .stream()
                .map(EntityMapper::toDomain)
                .toList();

        final List<EnergyReadingEntity> recentEntities = readingRepository
                .findRecentByRegion(reading.region(), properties.rollingWindow());
        final List<EnergyReading> rollingReadings = recentEntities.stream()
                .map(EntityMapper::toDomain)
                .toList();

        final EnergyAnalytics analytics = calculator.calculate(reading, todayReadings, rollingReadings);
        analyticsRepository.save(EntityMapper.toEntity(analytics));

        analyticsKafkaTemplate.send(KafkaTopics.ENERGY_ANALYTICS, analytics.region(), analytics)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish analytics at {}", analytics.timestamp(), ex);
                    } else {
                        log.info("Published analytics: peak={}MW, dailyAvg={}MW, rolling={}MW",
                                analytics.peakDemandMw(),
                                analytics.dailyAverageDemandMw(),
                                analytics.rollingAverageDemandMw());
                    }
                });
    }
}
