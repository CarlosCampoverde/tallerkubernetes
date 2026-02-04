// src/main/java/ec/edu/espe/zone_core/zone_core/services/ZoneService.java
package ec.edu.espe.zone_core.zone_core.services;

import ec.edu.espe.zone_core.zone_core.dto.SpacesResponseDTO;
import ec.edu.espe.zone_core.zone_core.dto.ZoneRequestDTO;
import ec.edu.espe.zone_core.zone_core.dto.ZoneResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ZoneService {
    ZoneResponseDTO createZone(ZoneRequestDTO dto, String clientIp, String clientHostname);
    ZoneResponseDTO updateZone(UUID id, ZoneRequestDTO dto, String clientIp, String clientHostname);
    List<ZoneResponseDTO> getAllZones();
    ZoneResponseDTO getZoneById(UUID id);
    void deleteZoneById(UUID id, String clientIp, String clientHostname);
    List<SpacesResponseDTO> getAvailableSpacesByZone(UUID zoneId);
}