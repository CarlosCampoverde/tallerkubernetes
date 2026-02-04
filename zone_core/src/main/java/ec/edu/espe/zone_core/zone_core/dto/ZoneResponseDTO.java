package ec.edu.espe.zone_core.zone_core.dto;

import ec.edu.espe.zone_core.zone_core.models.TypeZone;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ZoneResponseDTO {
    private UUID id;
    private String name;
    private String description;
    private Integer capacity;
    private TypeZone type;
    private boolean isActive;
    private Long totalSpaces;        // opcional: cuántos espacios tiene
    private Long availableSpaces;    // opcional: cuántos están AVAILABLE
}