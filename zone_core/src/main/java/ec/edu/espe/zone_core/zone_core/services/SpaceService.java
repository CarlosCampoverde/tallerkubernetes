package ec.edu.espe.zone_core.zone_core.services;

import ec.edu.espe.zone_core.zone_core.dto.SpacesRequestDTO;
import ec.edu.espe.zone_core.zone_core.dto.SpacesResponseDTO;
import ec.edu.espe.zone_core.zone_core.messaging.NotificationProducer;
import ec.edu.espe.zone_core.zone_core.models.Spaces;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

public interface SpaceService {
    SpacesResponseDTO createSpace(SpacesRequestDTO dto, String clientIp, String clientHostname);
    List<SpacesResponseDTO> getAllSpaces();
    List<SpacesResponseDTO> getSpacesByZone(UUID zoneId);
    SpacesResponseDTO updateSpace(UUID id, SpacesRequestDTO dto, String clientIp, String clientHostname);
    Spaces deleteSpace(UUID id, String clientIp, String clientHostname);
    SpacesResponseDTO getSpaceById(UUID id);
    List<SpacesResponseDTO> getAvailableSpaces();
}