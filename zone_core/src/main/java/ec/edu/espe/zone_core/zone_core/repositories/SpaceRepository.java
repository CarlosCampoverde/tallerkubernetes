package ec.edu.espe.zone_core.zone_core.repositories;

import ec.edu.espe.zone_core.zone_core.models.SpaceStatus;
import ec.edu.espe.zone_core.zone_core.models.Spaces;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface SpaceRepository extends JpaRepository<Spaces, UUID> {
    List<Spaces> findByZone_Id(UUID zoneId);
    List<Spaces> findByStatus(SpaceStatus status);
    List<Spaces> findByZone_IdAndStatus(UUID zoneId, SpaceStatus status);
    boolean existsByCodeAndActiveTrue(String code);
}
