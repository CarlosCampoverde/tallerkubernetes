package ec.edu.espe.zone_core.zone_core.dto;

import java.util.UUID;

import ec.edu.espe.zone_core.zone_core.models.SpaceStatus;
import lombok.Data;
import lombok.Builder;
import org.antlr.v4.runtime.misc.NotNull;

import java.util.UUID;

@Data
@Builder
public class SpacesRequestDTO {
    private String code;
    private SpaceStatus status;
    private boolean isReserved;
    private Integer priority;
    private Boolean active = true;
    private UUID zoneId;
    
}
