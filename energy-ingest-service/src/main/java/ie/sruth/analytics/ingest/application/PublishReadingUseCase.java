package ie.sruth.analytics.ingest.application;

import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public final class PublishReadingUseCase {

    private static final Logger log = LoggerFactory.getLogger(PublishReadingUseCase.class);

    private final KafkaTemplate<String, EnergyReading> kafkaTemplate;

    public PublishReadingUseCase(final KafkaTemplate<String, EnergyReading> kafkaTemplate) {
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate);
    }

    public void execute(final EnergyReading reading) {
        kafkaTemplate.send(KafkaTopics.ENERGY_READINGS, reading.region(), reading)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish energy reading at {}", reading.timestamp(), ex);
                    } else {
                        log.info("Published energy reading: region={}, demand={}MW, renewable={}%",
                                reading.region(), reading.demandMw(), reading.renewablePercentage());
                    }
                });
    }
}
