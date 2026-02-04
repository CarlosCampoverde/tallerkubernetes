package ec.edu.espe.zone_core.zone_core.dto;

import ec.edu.espe.zone_core.zone_core.models.SpaceStatus;
import lombok.Data;
import lombok.Builder;

import java.util.UUID;

@Data
@Builder
public class SpacesResponseDTO {
    private UUID id;
    private String code;
    private SpaceStatus status;
    private Integer priority;
    private UUID zoneId;
    private String zoneName;
}