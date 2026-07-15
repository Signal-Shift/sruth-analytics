package ie.sruth.analytics.alert.domain;

import ie.sruth.analytics.common.domain.AlertSeverity;
import ie.sruth.analytics.common.domain.AlertType;
import ie.sruth.analytics.common.domain.EnergyReading;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AlertRuleEngineTest {

    private final AlertRuleEngine engine = new AlertRuleEngine(
            BigDecimal.valueOf(30),
            BigDecimal.valueOf(5000),
            BigDecimal.valueOf(15)
    );

    @Test
    void shouldTriggerLowRenewableAlert_whenRenewableBelowThreshold() {
        // Arrange
        final EnergyReading reading = reading("4000", "20");

        // Act
        final var evaluations = engine.evaluate(reading, Optional.empty());

        // Assert
        assertThat(evaluations).anyMatch(e ->
                e.type() == AlertType.LOW_RENEWABLE
                        && e.triggered()
                        && e.severity() == AlertSeverity.WARNING);
    }

    @Test
    void shouldTriggerHighDemandAlert_whenDemandExceedsThreshold() {
        // Arrange
        final EnergyReading reading = reading("5500", "40");

        // Act
        final var evaluations = engine.evaluate(reading, Optional.empty());

        // Assert
        assertThat(evaluations).anyMatch(e ->
                e.type() == AlertType.HIGH_DEMAND && e.triggered());
    }

    @Test
    void shouldTriggerDemandSpikeAlert_whenDemandIncreasesRapidly() {
        // Arrange
        final EnergyReading previous = reading("4000", "40");
        final EnergyReading current = reading("5000", "40");

        // Act
        final var evaluations = engine.evaluate(current, Optional.of(previous));

        // Assert
        assertThat(evaluations).anyMatch(e ->
                e.type() == AlertType.DEMAND_SPIKE
                        && e.triggered()
                        && e.severity() == AlertSeverity.CRITICAL);
    }

    @Test
    void shouldNotTriggerAlerts_whenAllMetricsAreNormal() {
        // Arrange
        final EnergyReading reading = reading("4000", "45");

        // Act
        final var evaluations = engine.evaluate(reading, Optional.empty());

        // Assert
        assertThat(evaluations).noneMatch(AlertRuleEngine.AlertEvaluation::triggered);
    }

    private EnergyReading reading(final String demand, final String renewable) {
        return new EnergyReading(
                Instant.now(),
                "ROI",
                new BigDecimal(demand),
                BigDecimal.valueOf(1500),
                BigDecimal.ZERO,
                new BigDecimal(demand),
                new BigDecimal(renewable),
                Map.of()
        );
    }
}
