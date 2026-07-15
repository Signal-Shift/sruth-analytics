package ie.sruth.analytics.dashboard.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReadingRepository extends JpaRepository<ReadingEntity, UUID> {

    @Query(value = """
            SELECT * FROM energy_readings
            WHERE region = :region
            ORDER BY timestamp DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<ReadingEntity> findLatestByRegion(@Param("region") String region);

    @Query(value = """
            SELECT * FROM energy_readings
            WHERE region = :region AND timestamp >= :from
            ORDER BY timestamp ASC
            """, nativeQuery = true)
    List<ReadingEntity> findByRegionSince(
            @Param("region") String region,
            @Param("from") Instant from);
}
