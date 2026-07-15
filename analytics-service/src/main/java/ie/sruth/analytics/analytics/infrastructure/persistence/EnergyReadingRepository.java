package ie.sruth.analytics.analytics.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EnergyReadingRepository extends JpaRepository<EnergyReadingEntity, UUID> {

    @Query("""
            SELECT r FROM EnergyReadingEntity r
            WHERE r.region = :region AND r.timestamp >= :from
            ORDER BY r.timestamp ASC
            """)
    List<EnergyReadingEntity> findByRegionSince(
            @Param("region") String region,
            @Param("from") Instant from);

    @Query(value = """
            SELECT * FROM energy_readings
            WHERE region = :region
            ORDER BY timestamp DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<EnergyReadingEntity> findRecentByRegion(
            @Param("region") String region,
            @Param("limit") int limit);

    boolean existsByRegionAndTimestamp(String region, Instant timestamp);
}
