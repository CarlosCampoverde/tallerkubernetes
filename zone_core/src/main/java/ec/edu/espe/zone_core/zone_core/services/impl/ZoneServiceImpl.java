// src/main/java/ec/edu/espe/zone_core/zone_core/services/impl/ZoneServiceImpl.java
package ec.edu.espe.zone_core.zone_core.services.impl;

import ec.edu.espe.zone_core.zone_core.dto.SpacesResponseDTO;
import ec.edu.espe.zone_core.zone_core.dto.ZoneRequestDTO;
import ec.edu.espe.zone_core.zone_core.dto.ZoneResponseDTO;
import ec.edu.espe.zone_core.zone_core.messaging.NotificationProducer;
import ec.edu.espe.zone_core.zone_core.models.SpaceStatus;
import ec.edu.espe.zone_core.zone_core.models.Zone;
import ec.edu.espe.zone_core.zone_core.repositories.SpaceRepository;
import ec.edu.espe.zone_core.zone_core.repositories.ZoneRepository;
import ec.edu.espe.zone_core.zone_core.services.ZoneService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ZoneServiceImpl implements ZoneService {
    @Autowired
    private NotificationProducer notificationProducer;
    private final ZoneRepository zoneRepository;
    private final SpaceRepository spaceRepository;

    @Override
    @Transactional
    public ZoneResponseDTO createZone(ZoneRequestDTO dto, String clientIp, String clientHostname) {
        Zone zone = Zone.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .capacity(dto.getCapacity())
                .type(dto.getType())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();

        Zone saved = zoneRepository.save(zone);
        notificationProducer.sendZoneCreated(saved.getId(), saved.getName(), clientIp, clientHostname);
        return mapToResponseDTO(saved);
    }

    @Override
    @Transactional
    public ZoneResponseDTO updateZone(UUID id, ZoneRequestDTO dto, String clientIp, String clientHostname) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada: " + id));

        zone.setName(dto.getName());
        zone.setDescription(dto.getDescription());
        zone.setCapacity(dto.getCapacity());
        zone.setType(dto.getType());
        zone.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        Zone updated = zoneRepository.save(zone);
        notificationProducer.sendZoneUpdated(id, dto.getName(), clientIp, clientHostname);
        return mapToResponseDTO(updated);
    }

    @Override
    public List<ZoneResponseDTO> getAllZones() {
        return zoneRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ZoneResponseDTO getZoneById(UUID id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada: " + id));
        return mapToResponseDTO(zone);
    }

    @Override
    @Transactional
    public void deleteZoneById(UUID id, String clientIp, String clientHostname) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada: " + id));
        notificationProducer.sendZoneDeleted(id, zone.getName(), clientIp, clientHostname);
        zone.setActive(false);
        zoneRepository.save(zone);
    }

    @Override
    public List<SpacesResponseDTO> getAvailableSpacesByZone(UUID zoneId) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada"));

        return spaceRepository.findByZone_IdAndStatus(zoneId, SpaceStatus.AVAILABLE)
                .stream()
                .map(space -> SpacesResponseDTO.builder()
                        .id(space.getId())
                        .code(space.getCode())
                        .status(space.getStatus())
                        .priority(space.getPriority())
                        .zoneId(space.getZone().getId())
                        .zoneName(space.getZone().getName())
                        .build())
                .collect(Collectors.toList());
    }

    private ZoneResponseDTO mapToResponseDTO(Zone zone) {
        long totalSpaces = spaceRepository.findByZone_Id(zone.getId()).size();
        long availableSpaces = spaceRepository.findByZone_Id(zone.getId()).stream()
                .filter(s -> s.getStatus() == SpaceStatus.AVAILABLE)
                .count();

        return ZoneResponseDTO.builder()
                .id(zone.getId())
                .name(zone.getName())
                .description(zone.getDescription())
                .capacity(zone.getCapacity())
                .type(zone.getType())
                .isActive(zone.isActive())
                .totalSpaces(totalSpaces)
                .availableSpaces(availableSpaces)
                .build();
    }
}