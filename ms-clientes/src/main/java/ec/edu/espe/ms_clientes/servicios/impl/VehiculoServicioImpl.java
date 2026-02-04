package ec.edu.espe.ms_clientes.servicios.impl;

import ec.edu.espe.ms_clientes.dto.mapper.VehiculoMapper;
import ec.edu.espe.ms_clientes.dto.request.AutomovilRequestDto;
import ec.edu.espe.ms_clientes.dto.request.MotoRequestDto;
import ec.edu.espe.ms_clientes.dto.response.VehiculoResponseDto;
import ec.edu.espe.ms_clientes.messaging.NotificationProducer;
import ec.edu.espe.ms_clientes.models.Automovil;
import ec.edu.espe.ms_clientes.models.Moto;
import ec.edu.espe.ms_clientes.models.Persona;
import ec.edu.espe.ms_clientes.models.Vehiculo;
import ec.edu.espe.ms_clientes.repostiorios.PersonaRepositorio;
import ec.edu.espe.ms_clientes.repostiorios.VehiculoRepositorio;
import ec.edu.espe.ms_clientes.servicios.VehiculoServicio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class VehiculoServicioImpl implements VehiculoServicio {
    @Autowired
    private NotificationProducer notificationProducer;

    private final VehiculoRepositorio vehiculoRepositorio;
    private final PersonaRepositorio personaRepositorio;
    private final VehiculoMapper vehiculoMapper;

    @Override
    public VehiculoResponseDto crearMoto(MotoRequestDto dto, String clientIp, String clientHostname) {
        Persona propietario = buscarPropietarioPorIdentificacion(dto.getIdentificacionPropietario());

        Moto moto = vehiculoMapper.toMoto(dto);
        moto.setPropietario(propietario);

        if (vehiculoRepositorio.existsByPlacaAndActivoTrue(dto.getPlaca())) {
            throw new RuntimeException("Ya existe un vehículo activo con la placa: " + dto.getPlaca());
        }

        Vehiculo guardado = vehiculoRepositorio.save(moto);
        String marcaModelo = moto.getMarca() + " " + moto.getModelo();

        notificationProducer.sendMotoCreated(
                guardado.getId(),
                dto.getPlaca(),
                marcaModelo,
                clientIp,
                clientHostname
        );
        log.info("Moto registrada exitosamente: {}", dto.getPlaca());
        return vehiculoMapper.toDto(guardado);
    }

    @Override
    public VehiculoResponseDto crearAutomovil(AutomovilRequestDto dto, String clientIp, String clientHostname) {
        Persona propietario = buscarPropietarioPorIdentificacion(dto.getIdentificacionPropietario());

        Automovil auto = vehiculoMapper.toAutomovil(dto);
        auto.setPropietario(propietario);

        if (vehiculoRepositorio.existsByPlaca(dto.getPlaca())) {
            throw new RuntimeException("Ya existe un vehículo con la placa: " + dto.getPlaca());
        }

        Vehiculo guardado = vehiculoRepositorio.save(auto);
        String marcaModelo = auto.getMarca() + " " + auto.getModelo();

        notificationProducer.sendAutomovilCreated(
                guardado.getId(),
                dto.getPlaca(),
                marcaModelo,
                clientIp,
                clientHostname
        );
        log.info("Automóvil registrado exitosamente: {}", dto.getPlaca());
        return vehiculoMapper.toDto(guardado);
    }

    @Override
    public void eliminarVehiculo(UUID id, String clientIp, String clientHostname) {
        Vehiculo vehiculo = vehiculoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado con id: " + id));

        String placa = vehiculo.getPlaca();
        String marcaModelo = vehiculo.getMarca() + " " + vehiculo.getModelo();

        notificationProducer.sendVehiculoDeleted(
                id,
                placa,
                marcaModelo,
                clientIp,
                clientHostname
        );

        vehiculo.setActivo(false);
        vehiculoRepositorio.save(vehiculo);

        log.info("Vehículo eliminado (eliminación física): {}", id);
    }

    @Override
    public VehiculoResponseDto actualizarMoto(UUID id, MotoRequestDto dto, String clientIp, String clientHostname) {
        Moto existente = (Moto) vehiculoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Moto no encontrada"));

        Persona propietario = buscarPropietarioPorIdentificacion(dto.getIdentificacionPropietario());

        // Validación ignorando inactivos
        if (!existente.getPlaca().equals(dto.getPlaca()) && vehiculoRepositorio.existsByPlacaAndActivoTrue(dto.getPlaca())) {
            throw new RuntimeException("La nueva placa ya está registrada en un vehículo activo: " + dto.getPlaca());
        }

        existente.setPlaca(dto.getPlaca());
        existente.setMarca(dto.getMarca());
        existente.setModelo(dto.getModelo());
        existente.setColor(dto.getColor());
        existente.setAnioFabricacion(dto.getAnioFabricacion());
        existente.setCilindraje(dto.getCilindraje());
        existente.setTipo(dto.getTipo());
        existente.setTieneCasco(dto.getTieneCasco());
        existente.setPropietario(propietario);

        Vehiculo actualizado = vehiculoRepositorio.save(existente);
        String marcaModelo = existente.getMarca() + " " + existente.getModelo();

        notificationProducer.sendMotoUpdated(
                id,
                dto.getPlaca(),
                marcaModelo,
                clientIp,
                clientHostname
        );
        log.info("Moto actualizada: {}", id);
        return vehiculoMapper.toDto(actualizado);
    }

    @Override
    public VehiculoResponseDto actualizarAutomovil(UUID id, AutomovilRequestDto dto, String clientIp, String clientHostname) {
        Automovil existente = (Automovil) vehiculoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Automóvil no encontrado"));

        Persona propietario = buscarPropietarioPorIdentificacion(dto.getIdentificacionPropietario());

        if (!existente.getPlaca().equals(dto.getPlaca()) && vehiculoRepositorio.existsByPlacaAndActivoTrue(dto.getPlaca())) {
            throw new RuntimeException("La nueva placa ya está registrada: " + dto.getPlaca());
        }

        existente.setPlaca(dto.getPlaca());
        existente.setMarca(dto.getMarca());
        existente.setModelo(dto.getModelo());
        existente.setColor(dto.getColor());
        existente.setAnioFabricacion(dto.getAnioFabricacion());
        existente.setTipoCombustible(dto.getTipoCombustible());
        existente.setTipo(dto.getTipo());
        existente.setCilindraje(dto.getCilindraje());
        existente.setNumPuertas(dto.getNumPuertas());
        existente.setTraccion(dto.getTraccion());
        existente.setPropietario(propietario);

        Vehiculo actualizado = vehiculoRepositorio.save(existente);
        String marcaModelo = existente.getMarca() + " " + existente.getModelo();

        notificationProducer.sendAutomovilUpdated(
                id,
                dto.getPlaca(),
                marcaModelo,
                clientIp,
                clientHostname
        );
        log.info("Automóvil actualizado: {}", id);
        return vehiculoMapper.toDto(actualizado);
    }

    private Persona buscarPropietarioPorIdentificacion(String identificacion) {
        return personaRepositorio.findByIdentificacion(identificacion)
                .orElseThrow(() -> new RuntimeException("No existe una persona activa con identificación: " + identificacion));
    }

    @Override
    public VehiculoResponseDto findByPlaca(String placa) {
        Vehiculo vehiculo = vehiculoRepositorio.findByPlaca(placa)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado con placa: " + placa));

        // Opcional: verificar activo
        if (!vehiculo.getActivo()) {
            throw new RuntimeException("Vehículo inactivo");
        }

        return vehiculoMapper.toDto(vehiculo);
    }
}