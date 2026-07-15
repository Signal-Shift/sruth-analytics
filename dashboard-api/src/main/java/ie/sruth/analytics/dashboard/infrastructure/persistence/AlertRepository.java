package ie.sruth.analytics.dashboard.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<AlertEntity, UUID> {

    @Query(value = """
            SELECT * FROM energy_alerts
            WHERE region = :region AND active = true
            ORDER BY timestamp DESC
            """, nativeQuery = true)
    List<AlertEntity> findActiveByRegion(@Param("region") String region);
}
