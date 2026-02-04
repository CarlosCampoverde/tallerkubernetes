package ec.edu.espe.ms_clientes.controladores;

import ec.edu.espe.ms_clientes.dto.request.PersonaJuridicaRequestDto;
import ec.edu.espe.ms_clientes.dto.request.PersonaNaturalRequestDto;
import ec.edu.espe.ms_clientes.dto.response.PersonaResponseDto;
import ec.edu.espe.ms_clientes.servicios.PersonaServicio;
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

@RestController
@RequestMapping("/api/v1/personas")
@Validated
@RequiredArgsConstructor
@Slf4j
public class PersonaController {

    private final PersonaServicio personaServicio;

    @PostMapping("/natural")
    public ResponseEntity<PersonaResponseDto> crearPersonaNatural(
            @Valid @RequestBody PersonaNaturalRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        PersonaResponseDto response = personaServicio.crearPersonaNatural(dto, clientIp, clientHostname);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/natural/{id}")
    public ResponseEntity<PersonaResponseDto> actualizarPersonaNatural(
            @PathVariable UUID id,
            @Valid @RequestBody PersonaNaturalRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        PersonaResponseDto response = personaServicio.actualizarPersonaNatural(id, dto, clientIp, clientHostname);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/juridica")
    public ResponseEntity<PersonaResponseDto> crearPersonaJuridica(
            @Valid @RequestBody PersonaJuridicaRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        PersonaResponseDto response = personaServicio.crearPersonaJuridica(dto, clientIp, clientHostname);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/juridica/{id}")
    public ResponseEntity<PersonaResponseDto> actualizarPersonaJuridica(
            @PathVariable UUID id,
            @Valid @RequestBody PersonaJuridicaRequestDto dto,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        PersonaResponseDto response = personaServicio.actualizarPersonaJuridica(id, dto, clientIp, clientHostname);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PersonaResponseDto>> listarTodasPersonas() {
        log.info("Solicitud para listar todas las personas activas");
        List<PersonaResponseDto> response = personaServicio.findAllPersona();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/natural/activas")
    public ResponseEntity<List<PersonaResponseDto>> listarPersonasNaturalesActivas() {
        log.info("Solicitud para listar personas naturales activas");
        List<PersonaResponseDto> response = personaServicio.listarPersonasNaturales();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/juridica/activas")
    public ResponseEntity<List<PersonaResponseDto>> listarPersonasJuridicasActivas() {
        log.info("Solicitud para listar personas juridicas activas");
        List<PersonaResponseDto> response = personaServicio.listarPersonasJuridicas();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPersona(@PathVariable UUID id, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        personaServicio.eliminarPersona(id, clientIp, clientHostname);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{identificacion}")
    public ResponseEntity<PersonaResponseDto> getPersonaByIdentificacion(@PathVariable String identificacion) {
        PersonaResponseDto persona = personaServicio.findByIdentificacion(identificacion);
        return ResponseEntity.ok(persona);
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