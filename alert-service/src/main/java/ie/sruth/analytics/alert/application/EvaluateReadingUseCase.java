package ie.sruth.analytics.alert.application;

import ie.sruth.analytics.alert.domain.AlertRuleEngine;
import ie.sruth.analytics.alert.infrastructure.config.AlertProperties;
import ie.sruth.analytics.alert.infrastructure.persistence.EnergyAlertEntity;
import ie.sruth.analytics.alert.infrastructure.persistence.EnergyAlertRepository;
import ie.sruth.analytics.common.domain.EnergyAlert;
import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EvaluateReadingUseCase {

    private static final Logger log = LoggerFactory.getLogger(EvaluateReadingUseCase.class);

    private final AlertRuleEngine ruleEngine;
    private final EnergyAlertRepository alertRepository;
    private final KafkaTemplate<String, EnergyAlert> alertKafkaTemplate;
    private final AlertProperties properties;
    private final Map<String, EnergyReading> previousReadings = new ConcurrentHashMap<>();

    public EvaluateReadingUseCase(
            final AlertRuleEngine ruleEngine,
            final EnergyAlertRepository alertRepository,
            final KafkaTemplate<String, EnergyAlert> alertKafkaTemplate,
            final AlertProperties properties) {
        this.ruleEngine = ruleEngine;
        this.alertRepository = alertRepository;
        this.alertKafkaTemplate = alertKafkaTemplate;
        this.properties = properties;
    }

    @Transactional
    public void execute(final EnergyReading reading) {
        final String key = reading.region();
        final Optional<EnergyReading> previous = Optional.ofNullable(previousReadings.get(key))
                .filter(prev -> ChronoUnit.MINUTES.between(prev.timestamp(), reading.timestamp()) <= 10);

        final var evaluations = ruleEngine.evaluate(reading, previous);
        previousReadings.put(key, reading);

        for (final AlertRuleEngine.AlertEvaluation evaluation : evaluations) {
            if (evaluation.triggered()) {
                triggerAlert(reading, evaluation);
            } else {
                resolveAlert(reading.region(), evaluation.type());
            }
        }
    }

    private void triggerAlert(final EnergyReading reading, final AlertRuleEngine.AlertEvaluation evaluation) {
        final Optional<EnergyAlertEntity> existing = alertRepository
                .findByRegionAndTypeAndActiveTrue(reading.region(), evaluation.type());

        if (existing.isPresent()) {
            log.debug("Alert already active for type={}", evaluation.type());
            return;
        }

        final UUID alertId = UUID.randomUUID();
        final EnergyAlertEntity entity = new EnergyAlertEntity(
                alertId,
                reading.timestamp(),
                reading.region(),
                evaluation.type(),
                evaluation.severity(),
                evaluation.message()
        );
        alertRepository.save(entity);

        final EnergyAlert alert = new EnergyAlert(
                alertId,
                reading.timestamp(),
                reading.region(),
                evaluation.type(),
                evaluation.severity(),
                evaluation.message(),
                true
        );

        alertKafkaTemplate.send(KafkaTopics.ENERGY_ALERTS, reading.region(), alert);
        log.warn("Alert triggered: type={}, message={}", evaluation.type(), evaluation.message());
    }

    private void resolveAlert(final String region, final ie.sruth.analytics.common.domain.AlertType type) {
        alertRepository.findByRegionAndTypeAndActiveTrue(region, type)
                .ifPresent(entity -> {
                    entity.resolve();
                    alertRepository.save(entity);

                    final EnergyAlert resolved = new EnergyAlert(
                            entity.getId(),
                            Instant.now(),
                            region,
                            type,
                            entity.getSeverity(),
                            entity.getMessage() + " (resolved)",
                            false
                    );
                    alertKafkaTemplate.send(KafkaTopics.ENERGY_ALERTS, region, resolved);
                    log.info("Alert resolved: type={}", type);
                });
    }
}
