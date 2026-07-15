package ie.sruth.analytics.analytics.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "energy_analytics")
public class EnergyAnalyticsEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false, length = 10)
    private String region;

    @Column(name = "daily_average_demand_mw")
    private BigDecimal dailyAverageDemandMw;

    @Column(name = "peak_demand_mw")
    private BigDecimal peakDemandMw;

    @Column(name = "rolling_average_demand_mw")
    private BigDecimal rollingAverageDemandMw;

    @Column(name = "renewable_percentage")
    private BigDecimal renewablePercentage;

    @Column(name = "reading_count", nullable = false)
    private int readingCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EnergyAnalyticsEntity() {
    }

    public EnergyAnalyticsEntity(
            final UUID id,
            final Instant timestamp,
            final String region,
            final BigDecimal dailyAverageDemandMw,
            final BigDecimal peakDemandMw,
            final BigDecimal rollingAverageDemandMw,
            final BigDecimal renewablePercentage,
            final int readingCount) {
        this.id = id;
        this.timestamp = timestamp;
        this.region = region;
        this.dailyAverageDemandMw = dailyAverageDemandMw;
        this.peakDemandMw = peakDemandMw;
        this.rollingAverageDemandMw = rollingAverageDemandMw;
        this.renewablePercentage = renewablePercentage;
        this.readingCount = readingCount;
        this.createdAt = Instant.now();
    }
}
