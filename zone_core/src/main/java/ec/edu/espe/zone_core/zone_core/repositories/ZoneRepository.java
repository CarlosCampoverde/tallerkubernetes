package ec.edu.espe.zone_core.zone_core.repositories;

import ec.edu.espe.zone_core.zone_core.models.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ZoneRepository extends JpaRepository<Zone, UUID> {
}