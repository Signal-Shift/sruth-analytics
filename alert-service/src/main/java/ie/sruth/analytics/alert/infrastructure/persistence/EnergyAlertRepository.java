package ie.sruth.analytics.alert.infrastructure.persistence;

import ie.sruth.analytics.common.domain.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnergyAlertRepository extends JpaRepository<EnergyAlertEntity, UUID> {

    Optional<EnergyAlertEntity> findByRegionAndTypeAndActiveTrue(String region, AlertType type);

    List<EnergyAlertEntity> findByRegionAndActiveTrueOrderByTimestampDesc(String region);
}
