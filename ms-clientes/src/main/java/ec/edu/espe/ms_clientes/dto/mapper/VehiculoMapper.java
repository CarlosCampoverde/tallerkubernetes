package ec.edu.espe.ms_clientes.dto.mapper;

import ec.edu.espe.ms_clientes.dto.request.AutomovilRequestDto;
import ec.edu.espe.ms_clientes.dto.request.MotoRequestDto;
import ec.edu.espe.ms_clientes.dto.response.VehiculoResponseDto;
import ec.edu.espe.ms_clientes.models.*;
import org.springframework.stereotype.Component;

@Component
public class VehiculoMapper {
    public Automovil toAutomovil(AutomovilRequestDto dto) {
        if (dto == null) return null;

        return Automovil.builder()
                .placa(dto.getPlaca())
                .marca(dto.getMarca())
                .modelo(dto.getModelo())
                .color(dto.getColor())
                .anioFabricacion(dto.getAnioFabricacion())
                .tipoCombustible(dto.getTipoCombustible())
                .tipo(dto.getTipo())
                .cilindraje(dto.getCilindraje())
                .numPuertas(dto.getNumPuertas())
                .traccion(dto.getTraccion())
                .build();
    }

    public Moto toMoto(MotoRequestDto dto) {
        if (dto == null) return null;

        return Moto.builder()
                .placa(dto.getPlaca())
                .marca(dto.getMarca())
                .modelo(dto.getModelo())
                .color(dto.getColor())
                .anioFabricacion(dto.getAnioFabricacion())
                .cilindraje(dto.getCilindraje())
                .tipo(dto.getTipo())
                .tieneCasco(dto.getTieneCasco())
                .build();
    }

    public VehiculoResponseDto toDto(Vehiculo vehiculo) {
        if (vehiculo == null) return null;

        String tipoVehiculo = vehiculo instanceof Automovil ? "AUTOMOVIL" : "MOTO";

        String propietarioIdentificacion = vehiculo.getPropietario() != null
                ? vehiculo.getPropietario().getIdentificacion() : null;

        String propietarioNombre = vehiculo.getPropietario() != null
                ? obtenerNombreCompleto(vehiculo.getPropietario()) : null;

        VehiculoResponseDto.VehiculoResponseDtoBuilder builder = VehiculoResponseDto.builder()
                .id(vehiculo.getId())
                .placa(vehiculo.getPlaca())
                .marca(vehiculo.getMarca())
                .modelo(vehiculo.getModelo())
                .color(vehiculo.getColor())
                .anioFabricacion(vehiculo.getAnioFabricacion())
                .tipoVehiculo(tipoVehiculo)
                .cilindraje(obtenerCilindraje(vehiculo))
                .propietarioIdentificacion(propietarioIdentificacion)
                .propietarioNombre(propietarioNombre)
                .activo(vehiculo.getActivo())
                .fechaRegistro(vehiculo.getFechaRegistro());

        if (vehiculo instanceof Automovil auto) {
            builder.tipoCombustible(auto.getTipoCombustible())
                    .tipoAutomovil(auto.getTipo())
                    .numPuertas(auto.getNumPuertas())
                    .traccion(auto.getTraccion());
        }

        if (vehiculo instanceof Moto moto) {
            builder.tipoMoto(moto.getTipo())
                    .tieneCasco(moto.getTieneCasco());
        }

        return builder.build();
    }

    private Integer obtenerCilindraje(Vehiculo v) {
        if (v instanceof Automovil a) {
            return a.getCilindraje() != null ? a.getCilindraje().intValue() : null;
        }
        if (v instanceof Moto m) {
            return m.getCilindraje();
        }
        return null;
    }

    private String obtenerNombreCompleto(Persona p) {
        if (p instanceof PersonaNatural pn) {
            return pn.getNombre() + " " + pn.getApellido();
        } else if (p instanceof PersonaJuridica pj) {
            return pj.getRazonSocial();
        }
        return p.getNombre();
    }
}