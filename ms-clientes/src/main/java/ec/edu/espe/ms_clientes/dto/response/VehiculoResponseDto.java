package ec.edu.espe.ms_clientes.dto.response;

import ec.edu.espe.ms_clientes.models.TipoAutomovil;
import ec.edu.espe.ms_clientes.models.TipoCombustible;
import ec.edu.espe.ms_clientes.models.TipoMoto;
import ec.edu.espe.ms_clientes.models.Traccion;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class VehiculoResponseDto {
    private UUID id;
    private String placa;
    private String marca;
    private String modelo;
    private String color;
    private Integer anioFabricacion;
    private String tipoVehiculo; // "AUTOMOVIL" o "MOTO"

    // Campos comunes a ambos
    private Integer cilindraje;        // tanto auto como moto lo tienen

    // Campos solo de Automóvil (serán null en moto)
    private TipoCombustible tipoCombustible;
    private TipoAutomovil tipoAutomovil;
    private Integer numPuertas;
    private Traccion traccion;

    // Campos solo de Moto (serán null en automóvil)
    private TipoMoto tipoMoto;
    private Boolean tieneCasco;

    // Propietario
    private String propietarioIdentificacion;
    private String propietarioNombre;

    private Boolean activo;
    private LocalDateTime fechaRegistro;
}
