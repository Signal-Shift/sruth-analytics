package ie.sruth.analytics.alert.infrastructure.kafka;

import ie.sruth.analytics.alert.application.EvaluateReadingUseCase;
import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public final class EnergyReadingConsumer {

    private static final Logger log = LoggerFactory.getLogger(EnergyReadingConsumer.class);

    private final EvaluateReadingUseCase evaluateReadingUseCase;

    public EnergyReadingConsumer(final EvaluateReadingUseCase evaluateReadingUseCase) {
        this.evaluateReadingUseCase = evaluateReadingUseCase;
    }

    @KafkaListener(topics = KafkaTopics.ENERGY_READINGS, groupId = "alert-service")
    public void consume(final EnergyReading reading) {
        log.debug("Evaluating reading for alerts at {}", reading.timestamp());
        evaluateReadingUseCase.execute(reading);
    }
}
