package ie.sruth.analytics.analytics.infrastructure.kafka;

import ie.sruth.analytics.analytics.application.ProcessReadingUseCase;
import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public final class EnergyReadingConsumer {

    private static final Logger log = LoggerFactory.getLogger(EnergyReadingConsumer.class);

    private final ProcessReadingUseCase processReadingUseCase;

    public EnergyReadingConsumer(final ProcessReadingUseCase processReadingUseCase) {
        this.processReadingUseCase = processReadingUseCase;
    }

    @KafkaListener(topics = KafkaTopics.ENERGY_READINGS, groupId = "analytics-service")
    public void consume(final EnergyReading reading) {
        log.info("Received energy reading at {} demand={}MW", reading.timestamp(), reading.demandMw());
        try {
            processReadingUseCase.execute(reading);
        } catch (Exception e) {
            log.error("Failed to process energy reading at {}", reading.timestamp(), e);
            throw e;
        }
    }
}
