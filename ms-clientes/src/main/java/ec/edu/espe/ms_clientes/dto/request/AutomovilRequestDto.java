package ec.edu.espe.ms_clientes.dto.request;

import ec.edu.espe.ms_clientes.models.TipoAutomovil;
import ec.edu.espe.ms_clientes.models.TipoCombustible;
import ec.edu.espe.ms_clientes.models.Traccion;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AutomovilRequestDto extends VehiculoRequestDto {
    @NotNull(message = "El tipo de combustible es obligatorio")
    private TipoCombustible tipoCombustible;

    @NotNull(message = "El tipo de automóvil es obligatorio")
    private TipoAutomovil tipo;

    @NotNull(message = "El cilindraje es obligatorio")
    @DecimalMin(value = "0.5", message = "El cilindraje mínimo es 0.5")
    @DecimalMax(value = "10.0", message = "El cilindraje máximo permitido es 10.0")
    private Float cilindraje;

    @NotNull(message = "El número de puertas es obligatorio")
    @Min(2) @Max(6)
    private Integer numPuertas;

    private Traccion traccion;
}
