package ec.edu.espe.ms_clientes.controladores;

import ec.edu.espe.ms_clientes.dto.mapper.VehiculoMapper;
import ec.edu.espe.ms_clientes.dto.request.AutomovilRequestDto;
import ec.edu.espe.ms_clientes.dto.request.MotoRequestDto;
import ec.edu.espe.ms_clientes.dto.response.VehiculoResponseDto;
import ec.edu.espe.ms_clientes.models.Persona;
import ec.edu.espe.ms_clientes.models.Vehiculo;
import ec.edu.espe.ms_clientes.repostiorios.PersonaRepositorio;
import ec.edu.espe.ms_clientes.repostiorios.VehiculoRepositorio;
import ec.edu.espe.ms_clientes.servicios.VehiculoServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/vehiculos")
@Validated
@RequiredArgsConstructor
@Slf4j
public class VehiculoController {

    private final VehiculoServicio vehiculoServicio;

    private final PersonaRepositorio personaRepositorio;
    private final VehiculoRepositorio vehiculoRepositorio;
    private final VehiculoMapper vehiculoMapper;

    @PostMapping("/moto")
    public ResponseEntity<VehiculoResponseDto> crearMoto(
            @Valid @RequestBody MotoRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        VehiculoResponseDto response = vehiculoServicio.crearMoto(dto, clientIp, clientHostname);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/moto/{id}")
    public ResponseEntity<VehiculoResponseDto> actualizarMoto(
            @PathVariable UUID id,
            @Valid @RequestBody MotoRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        VehiculoResponseDto response = vehiculoServicio.actualizarMoto(id, dto, clientIp, clientHostname);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/automovil")
    public ResponseEntity<VehiculoResponseDto> crearAutomovil(
            @Valid @RequestBody AutomovilRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        VehiculoResponseDto response = vehiculoServicio.crearAutomovil(dto, clientIp, clientHostname);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/automovil/{id}")
    public ResponseEntity<VehiculoResponseDto> actualizarAutomovil(
            @PathVariable UUID id,
            @Valid @RequestBody AutomovilRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        VehiculoResponseDto response = vehiculoServicio.actualizarAutomovil(id, dto, clientIp, clientHostname);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable UUID id, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        vehiculoServicio.eliminarVehiculo(id, clientIp, clientHostname);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{placa}")
    public ResponseEntity<VehiculoResponseDto> getVehiculoByPlaca(@PathVariable String placa) {
        VehiculoResponseDto vehiculo = vehiculoServicio.findByPlaca(placa);
        return ResponseEntity.ok(vehiculo);
    }

    @GetMapping("/propietario/{identificacion}")
    public ResponseEntity<List<VehiculoResponseDto>> getVehiculosByPropietarioIdentificacion(
            @PathVariable String identificacion) {

        log.info("Buscando vehículos para propietario con identificación: {}", identificacion);

        // 1. Buscar persona por identificación
        Persona persona = personaRepositorio.findByIdentificacion(identificacion)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con identificación: " + identificacion));

        // 2. Buscar vehículos activos de esta persona
        // Necesitas agregar este método al repositorio
        List<Vehiculo> vehiculos = vehiculoRepositorio.findByPropietarioAndActivoTrue(persona);

        // 3. Mapear a DTOs
        List<VehiculoResponseDto> response = vehiculos.stream()
                .map(vehiculoMapper::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }

        ip = request.getRemoteAddr();

        if ("0:0:0:0:0:0:0:1".equals(ip) || "127.0.0.1".equals(ip)) {
            try {
                Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                while (interfaces.hasMoreElements()) {
                    NetworkInterface ni = interfaces.nextElement();
                    if (ni.isUp() && !ni.isLoopback() && !ni.isVirtual()) {
                        Enumeration<InetAddress> addrs = ni.getInetAddresses();
                        while (addrs.hasMoreElements()) {
                            InetAddress addr = addrs.nextElement();
                            if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                                return addr.getHostAddress(); // ej: 192.168.1.50
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // fallback
            }
            return "localhost (development)";
        }

        return ip;
    }

    private String getClientHostname(HttpServletRequest request) {
        String host = request.getRemoteHost();

        if (host.equals(request.getRemoteAddr()) || "0:0:0:0:0:0:0:1".equals(host)) {
            try {
                InetAddress addr = InetAddress.getLocalHost();
                return addr.getHostName();
            } catch (Exception e) {
                return "localhost";
            }
        }
        return host;
    }
}