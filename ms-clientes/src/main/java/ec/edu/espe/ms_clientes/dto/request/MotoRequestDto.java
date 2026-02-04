package ec.edu.espe.ms_clientes.dto.request;

import ec.edu.espe.ms_clientes.models.TipoMoto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MotoRequestDto extends VehiculoRequestDto{
    @NotNull(message = "El cilindraje es obligatorio")
    @Min(value = 50, message = "El cilindraje mínimo para motos es 50cc")
    @Max(value = 3000, message = "El cilindraje máximo permitido es 3000cc")
    private Integer cilindraje;

    @NotNull(message = "El tipo de moto es obligatorio")
    private TipoMoto tipo;

    @NotNull(message = "Indicar si incluye casco")
    private Boolean tieneCasco;
}
