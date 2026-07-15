package ie.sruth.analytics.analytics.domain;

import ie.sruth.analytics.common.domain.EnergyAnalytics;
import ie.sruth.analytics.common.domain.EnergyReading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Pure domain logic for computing energy analytics from historical readings.
 */
public final class AnalyticsCalculator {

    public EnergyAnalytics calculate(
            final EnergyReading currentReading,
            final List<EnergyReading> todayReadings,
            final List<EnergyReading> rollingWindowReadings) {

        Objects.requireNonNull(currentReading, "currentReading must not be null");

        final List<EnergyReading> today = todayReadings == null ? List.of() : todayReadings;
        final List<EnergyReading> rolling = rollingWindowReadings == null ? List.of() : rollingWindowReadings;

        final BigDecimal dailyAverage = averageDemand(today);
        final BigDecimal peakDemand = peakDemand(today);
        final BigDecimal rollingAverage = averageDemand(rolling);

        return new EnergyAnalytics(
                currentReading.timestamp(),
                currentReading.region(),
                dailyAverage,
                peakDemand,
                rollingAverage,
                currentReading.renewablePercentage(),
                today.size()
        );
    }

    public boolean isSameDay(final Instant timestamp, final Instant reference) {
        final var timestampDate = timestamp.atZone(ZoneOffset.UTC).toLocalDate();
        final var referenceDate = reference.atZone(ZoneOffset.UTC).toLocalDate();
        return timestampDate.equals(referenceDate);
    }

    private BigDecimal averageDemand(final List<EnergyReading> readings) {
        if (readings.isEmpty()) {
            return BigDecimal.ZERO;
        }
        final BigDecimal sum = readings.stream()
                .map(EnergyReading::demandMw)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(readings.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal peakDemand(final List<EnergyReading> readings) {
        return readings.stream()
                .map(EnergyReading::demandMw)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }
}
