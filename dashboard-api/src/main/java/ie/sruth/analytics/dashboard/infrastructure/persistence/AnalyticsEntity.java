package ie.sruth.analytics.dashboard.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "energy_analytics")
public class AnalyticsEntity {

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

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getRegion() {
        return region;
    }

    public BigDecimal getDailyAverageDemandMw() {
        return dailyAverageDemandMw;
    }

    public BigDecimal getPeakDemandMw() {
        return peakDemandMw;
    }

    public BigDecimal getRollingAverageDemandMw() {
        return rollingAverageDemandMw;
    }

    public BigDecimal getRenewablePercentage() {
        return renewablePercentage;
    }

    public int getReadingCount() {
        return readingCount;
    }
}
