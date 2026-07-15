package ie.sruth.analytics.analytics.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "energy_readings")
public class EnergyReadingEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false, length = 10)
    private String region;

    @Column(name = "demand_mw")
    private BigDecimal demandMw;

    @Column(name = "wind_generation_mw")
    private BigDecimal windGenerationMw;

    @Column(name = "solar_generation_mw")
    private BigDecimal solarGenerationMw;

    @Column(name = "total_generation_mw")
    private BigDecimal totalGenerationMw;

    @Column(name = "renewable_percentage")
    private BigDecimal renewablePercentage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "fuel_mix", columnDefinition = "jsonb")
    private Map<String, BigDecimal> fuelMix;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EnergyReadingEntity() {
    }

    public EnergyReadingEntity(
            final UUID id,
            final Instant timestamp,
            final String region,
            final BigDecimal demandMw,
            final BigDecimal windGenerationMw,
            final BigDecimal solarGenerationMw,
            final BigDecimal totalGenerationMw,
            final BigDecimal renewablePercentage,
            final Map<String, BigDecimal> fuelMix) {
        this.id = id;
        this.timestamp = timestamp;
        this.region = region;
        this.demandMw = demandMw;
        this.windGenerationMw = windGenerationMw;
        this.solarGenerationMw = solarGenerationMw;
        this.totalGenerationMw = totalGenerationMw;
        this.renewablePercentage = renewablePercentage;
        this.fuelMix = fuelMix;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getRegion() {
        return region;
    }

    public BigDecimal getDemandMw() {
        return demandMw;
    }

    public BigDecimal getWindGenerationMw() {
        return windGenerationMw;
    }

    public BigDecimal getSolarGenerationMw() {
        return solarGenerationMw;
    }

    public BigDecimal getTotalGenerationMw() {
        return totalGenerationMw;
    }

    public BigDecimal getRenewablePercentage() {
        return renewablePercentage;
    }

    public Map<String, BigDecimal> getFuelMix() {
        return fuelMix;
    }
}
