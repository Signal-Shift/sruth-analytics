package ie.sruth.analytics.analytics.infrastructure.persistence;

import ie.sruth.analytics.common.domain.EnergyAnalytics;
import ie.sruth.analytics.common.domain.EnergyReading;

import java.util.UUID;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static EnergyReadingEntity toEntity(final EnergyReading reading) {
        return new EnergyReadingEntity(
                UUID.randomUUID(),
                reading.timestamp(),
                reading.region(),
                reading.demandMw(),
                reading.windGenerationMw(),
                reading.solarGenerationMw(),
                reading.totalGenerationMw(),
                reading.renewablePercentage(),
                reading.fuelMix()
        );
    }

    public static EnergyReading toDomain(final EnergyReadingEntity entity) {
        return new EnergyReading(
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

    public static EnergyAnalyticsEntity toEntity(final EnergyAnalytics analytics) {
        return new EnergyAnalyticsEntity(
                UUID.randomUUID(),
                analytics.timestamp(),
                analytics.region(),
                analytics.dailyAverageDemandMw(),
                analytics.peakDemandMw(),
                analytics.rollingAverageDemandMw(),
                analytics.renewablePercentage(),
                analytics.readingCount()
        );
    }
}
