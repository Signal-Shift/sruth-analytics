package ie.sruth.analytics.dashboard.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AnalyticsRepository extends JpaRepository<AnalyticsEntity, UUID> {

    @Query(value = """
            SELECT * FROM energy_analytics
            WHERE region = :region
            ORDER BY timestamp DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<AnalyticsEntity> findLatestByRegion(@Param("region") String region);
}
