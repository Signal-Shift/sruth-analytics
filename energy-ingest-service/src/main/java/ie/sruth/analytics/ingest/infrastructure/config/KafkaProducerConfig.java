package ie.sruth.analytics.ingest.infrastructure.config;

import ie.sruth.analytics.common.config.JsonConfig;
import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.common.kafka.KafkaTopics;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(IngestProperties.class)
public class KafkaProducerConfig {

    @Bean
    public ProducerFactory<String, EnergyReading> energyReadingProducerFactory(
            final org.springframework.boot.autoconfigure.kafka.KafkaProperties kafkaProperties) {
        final Map<String, Object> config = new HashMap<>(kafkaProperties.buildProducerProperties(null));
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(),
                new JsonSerializer<>(JsonConfig.createObjectMapper()));
    }

    @Bean
    public KafkaTemplate<String, EnergyReading> energyReadingKafkaTemplate(
            final ProducerFactory<String, EnergyReading> energyReadingProducerFactory) {
        return new KafkaTemplate<>(energyReadingProducerFactory);
    }

    @Bean
    public String energyReadingsTopic() {
        return KafkaTopics.ENERGY_READINGS;
    }
}
