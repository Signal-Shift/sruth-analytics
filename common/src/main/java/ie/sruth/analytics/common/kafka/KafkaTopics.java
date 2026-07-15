package ie.sruth.analytics.common.kafka;

/**
 * Kafka topic names used across all services.
 */
public final class KafkaTopics {

    public static final String ENERGY_READINGS = "energy-readings";
    public static final String ENERGY_ANALYTICS = "energy-analytics";
    public static final String ENERGY_ALERTS = "energy-alerts";

    private KafkaTopics() {
    }
}
