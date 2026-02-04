package ec.edu.espe.ms_clientes.servicios;

import ec.edu.espe.ms_clientes.dto.request.AutomovilRequestDto;
import ec.edu.espe.ms_clientes.dto.request.MotoRequestDto;
import ec.edu.espe.ms_clientes.dto.response.VehiculoResponseDto;

import java.util.UUID;

public interface VehiculoServicio {
    VehiculoResponseDto crearMoto(MotoRequestDto dto, String clientIp, String clientHostname);
    VehiculoResponseDto crearAutomovil(AutomovilRequestDto dto, String clientIp, String clientHostname);
    void eliminarVehiculo(UUID id, String clientIp, String clientHostname);
    VehiculoResponseDto actualizarMoto(UUID id, MotoRequestDto dto, String clientIp, String clientHostname);
    VehiculoResponseDto actualizarAutomovil(UUID id, AutomovilRequestDto dto, String clientIp, String clientHostname);
    VehiculoResponseDto findByPlaca(String placa);
}
