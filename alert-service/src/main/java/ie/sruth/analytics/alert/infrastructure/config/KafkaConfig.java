package ie.sruth.analytics.alert.infrastructure.config;

import ie.sruth.analytics.alert.domain.AlertRuleEngine;
import ie.sruth.analytics.common.config.JsonConfig;
import ie.sruth.analytics.common.domain.EnergyAlert;
import ie.sruth.analytics.common.domain.EnergyReading;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(AlertProperties.class)
public class KafkaConfig {

    @Bean
    public AlertRuleEngine alertRuleEngine(final AlertProperties properties) {
        return new AlertRuleEngine(
                properties.renewableThreshold(),
                properties.demandThreshold(),
                properties.spikePercent()
        );
    }

    @Bean
    public ConsumerFactory<String, EnergyReading> energyReadingConsumerFactory(final KafkaProperties kafkaProperties) {
        final Map<String, Object> config = new HashMap<>(kafkaProperties.buildConsumerProperties(null));
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "ie.sruth.analytics.common.domain");
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE, EnergyReading.class.getName());
        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(),
                new JsonDeserializer<>(JsonConfig.createObjectMapper()));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, EnergyReading> kafkaListenerContainerFactory(
            final ConsumerFactory<String, EnergyReading> energyReadingConsumerFactory) {
        final ConcurrentKafkaListenerContainerFactory<String, EnergyReading> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(energyReadingConsumerFactory);
        return factory;
    }

    @Bean
    public ProducerFactory<String, EnergyAlert> alertProducerFactory(final KafkaProperties kafkaProperties) {
        final Map<String, Object> config = new HashMap<>(kafkaProperties.buildProducerProperties(null));
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(),
                new JsonSerializer<>(JsonConfig.createObjectMapper()));
    }

    @Bean
    public KafkaTemplate<String, EnergyAlert> alertKafkaTemplate(
            final ProducerFactory<String, EnergyAlert> alertProducerFactory) {
        return new KafkaTemplate<>(alertProducerFactory);
    }
}
