package ie.sruth.analytics.analytics.domain;

import ie.sruth.analytics.common.domain.EnergyAnalytics;
import ie.sruth.analytics.common.domain.EnergyReading;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsCalculatorTest {

    private final AnalyticsCalculator calculator = new AnalyticsCalculator();

    @Test
    void shouldCalculateDailyAverageAndPeakDemand_whenMultipleReadingsProvided() {
        // Arrange
        final Instant now = Instant.parse("2026-07-15T12:00:00Z");
        final EnergyReading current = reading(now, "4000");
        final List<EnergyReading> today = List.of(
                reading(Instant.parse("2026-07-15T08:00:00Z"), "3000"),
                reading(Instant.parse("2026-07-15T10:00:00Z"), "5000"),
                current
        );

        // Act
        final EnergyAnalytics analytics = calculator.calculate(current, today, today);

        // Assert
        assertThat(analytics.dailyAverageDemandMw()).isEqualByComparingTo("4000");
        assertThat(analytics.peakDemandMw()).isEqualByComparingTo("5000");
        assertThat(analytics.rollingAverageDemandMw()).isEqualByComparingTo("4000");
        assertThat(analytics.readingCount()).isEqualTo(3);
    }

    @Test
    void shouldReturnZeroAverages_whenNoHistoricalReadingsExist() {
        // Arrange
        final EnergyReading current = reading(Instant.now(), "4200");

        // Act
        final EnergyAnalytics analytics = calculator.calculate(current, List.of(), List.of());

        // Assert
        assertThat(analytics.dailyAverageDemandMw()).isEqualByComparingTo("0");
        assertThat(analytics.peakDemandMw()).isEqualByComparingTo("0");
    }

    private EnergyReading reading(final Instant timestamp, final String demand) {
        return new EnergyReading(
                timestamp,
                "ROI",
                new BigDecimal(demand),
                BigDecimal.valueOf(1500),
                BigDecimal.ZERO,
                new BigDecimal(demand),
                BigDecimal.valueOf(35),
                Map.of("WIND", BigDecimal.valueOf(1500))
        );
    }
}
