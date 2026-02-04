package ec.edu.espe.zone_core.zone_core.services.impl;

import ec.edu.espe.zone_core.zone_core.dto.SpacesRequestDTO;
import ec.edu.espe.zone_core.zone_core.dto.SpacesResponseDTO;
import ec.edu.espe.zone_core.zone_core.messaging.NotificationProducer;
import ec.edu.espe.zone_core.zone_core.models.Spaces;
import ec.edu.espe.zone_core.zone_core.models.Zone;
import ec.edu.espe.zone_core.zone_core.models.SpaceStatus;
import ec.edu.espe.zone_core.zone_core.repositories.SpaceRepository;
import ec.edu.espe.zone_core.zone_core.repositories.ZoneRepository;
import ec.edu.espe.zone_core.zone_core.services.SpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SpaceServiceImpl implements SpaceService {
    @Autowired
    private NotificationProducer notificationProducer;
    private final SpaceRepository spaceRepository;
    private final ZoneRepository zoneRepository;

    @Override
    @Transactional
    public SpacesResponseDTO createSpace(SpacesRequestDTO dto, String clientIp, String clientHostname) {
        Zone zone = zoneRepository.findById(dto.getZoneId())
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada con id: " + dto.getZoneId()));

        if (spaceRepository.existsByCodeAndActiveTrue(dto.getCode())) {
            throw new RuntimeException("Ya existe un espacio activo con el código: " + dto.getCode());
        }

        Spaces space = Spaces.builder()
                .code(dto.getCode())
                .status(dto.getStatus() != null ? dto.getStatus() : SpaceStatus.AVAILABLE)
                .priority(dto.getPriority())
                .zone(zone)
                .active(dto.getActive() != null ? dto.getActive() : true)
                .build();

        Spaces saved = spaceRepository.save(space);

        notificationProducer.sendSpaceCreated(saved.getId(), saved.getCode(), saved.getZone().getId(), clientIp, clientHostname);
        return mapToResponseDTO(saved);
    }

    @Override
    @Transactional
    public SpacesResponseDTO updateSpace(UUID id, SpacesRequestDTO dto, String clientIp, String clientHostname) {
        Spaces space = spaceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Espacio no encontrado con id: " + id));

        Zone zone = zoneRepository.findById(dto.getZoneId())
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada con id: " + dto.getZoneId()));

        space.setCode(dto.getCode());
        space.setStatus(dto.getStatus());
        space.setPriority(dto.getPriority());
        space.setZone(zone);

        Spaces updated = spaceRepository.save(space);
        notificationProducer.sendSpaceUpdated(id, dto.getCode(), dto.getZoneId(), clientIp, clientHostname);
        return mapToResponseDTO(updated);
    }

    @Override
    public List<SpacesResponseDTO> getAllSpaces() {
        return spaceRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SpacesResponseDTO> getSpacesByZone(UUID zoneId) {
        return spaceRepository.findByZone_Id(zoneId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Spaces deleteSpace(UUID id, String clientIp, String clientHostname) {
        Spaces space = spaceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Espacio no encontrado con id: " + id));
        space.setActive(false);
        spaceRepository.save(space);
        notificationProducer.sendSpaceDeleted(id, space.getCode(), space.getZone().getId(), clientIp, clientHostname);
        return space;
    }

    @Override
    public SpacesResponseDTO getSpaceById(UUID id) {
        return spaceRepository.findById(id)
                .map(this::mapToResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Espacio no encontrado con id: " + id));
    }

    @Override
    public List<SpacesResponseDTO> getAvailableSpaces() {
        return spaceRepository.findByStatus(SpaceStatus.AVAILABLE)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private SpacesResponseDTO mapToResponseDTO(Spaces space) {
        return SpacesResponseDTO.builder()
                .id(space.getId())
                .code(space.getCode())
                .status(space.getStatus())
                .priority(space.getPriority())
                .zoneId(space.getZone().getId())
                .zoneName(space.getZone().getName())
                .build();
    }
}