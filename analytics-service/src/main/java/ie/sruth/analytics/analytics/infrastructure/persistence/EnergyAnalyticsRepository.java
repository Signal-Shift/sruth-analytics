package ie.sruth.analytics.analytics.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EnergyAnalyticsRepository extends JpaRepository<EnergyAnalyticsEntity, UUID> {
}
