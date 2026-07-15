package ie.sruth.analytics.alert.domain;

import ie.sruth.analytics.common.domain.AlertSeverity;
import ie.sruth.analytics.common.domain.AlertType;
import ie.sruth.analytics.common.domain.EnergyReading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Evaluates alert rules against energy readings.
 */
public final class AlertRuleEngine {

    private final BigDecimal renewableThreshold;
    private final BigDecimal demandThreshold;
    private final BigDecimal spikePercent;

    public AlertRuleEngine(
            final BigDecimal renewableThreshold,
            final BigDecimal demandThreshold,
            final BigDecimal spikePercent) {
        this.renewableThreshold = Objects.requireNonNull(renewableThreshold);
        this.demandThreshold = Objects.requireNonNull(demandThreshold);
        this.spikePercent = Objects.requireNonNull(spikePercent);
    }

    public List<AlertEvaluation> evaluate(
            final EnergyReading current,
            final Optional<EnergyReading> previous) {

        final List<AlertEvaluation> evaluations = new ArrayList<>();

        if (current.renewablePercentage().compareTo(renewableThreshold) < 0) {
            evaluations.add(new AlertEvaluation(
                    AlertType.LOW_RENEWABLE,
                    AlertSeverity.WARNING,
                    "Renewable generation dropped to %s%% (threshold: %s%%)"
                            .formatted(current.renewablePercentage(), renewableThreshold),
                    true
            ));
        } else {
            evaluations.add(new AlertEvaluation(AlertType.LOW_RENEWABLE, AlertSeverity.INFO, "", false));
        }

        if (current.demandMw().compareTo(demandThreshold) > 0) {
            evaluations.add(new AlertEvaluation(
                    AlertType.HIGH_DEMAND,
                    AlertSeverity.WARNING,
                    "Demand exceeded %s MW (current: %s MW)"
                            .formatted(demandThreshold, current.demandMw()),
                    true
            ));
        } else {
            evaluations.add(new AlertEvaluation(AlertType.HIGH_DEMAND, AlertSeverity.INFO, "", false));
        }

        previous.ifPresent(prev -> {
            if (prev.demandMw().compareTo(BigDecimal.ZERO) > 0) {
                final BigDecimal increase = current.demandMw()
                        .subtract(prev.demandMw())
                        .multiply(BigDecimal.valueOf(100))
                        .divide(prev.demandMw(), 2, RoundingMode.HALF_UP);

                if (increase.compareTo(spikePercent) > 0) {
                    evaluations.add(new AlertEvaluation(
                            AlertType.DEMAND_SPIKE,
                            AlertSeverity.CRITICAL,
                            "Demand spiked by %s%% in under 10 minutes (from %s MW to %s MW)"
                                    .formatted(increase, prev.demandMw(), current.demandMw()),
                            true
                    ));
                } else {
                    evaluations.add(new AlertEvaluation(AlertType.DEMAND_SPIKE, AlertSeverity.INFO, "", false));
                }
            }
        });

        return evaluations;
    }

    public record AlertEvaluation(
            AlertType type,
            AlertSeverity severity,
            String message,
            boolean triggered
    ) {
    }
}
