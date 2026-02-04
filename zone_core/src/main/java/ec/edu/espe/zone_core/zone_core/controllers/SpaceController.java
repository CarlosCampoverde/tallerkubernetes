// src/main/java/ec/edu/espe/zone_core/zone_core/controllers/SpaceController.java
package ec.edu.espe.zone_core.zone_core.controllers;

import ec.edu.espe.zone_core.zone_core.dto.SpacesRequestDTO;
import ec.edu.espe.zone_core.zone_core.dto.SpacesResponseDTO;
import ec.edu.espe.zone_core.zone_core.services.SpaceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/spaces")
public class SpaceController {

    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @PostMapping
    public ResponseEntity<SpacesResponseDTO> createSpace(@RequestBody SpacesRequestDTO dto, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String hostname = getClientHostname(request);

        SpacesResponseDTO response = spaceService.createSpace(dto, clientIp, hostname);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SpacesResponseDTO>> getAllSpaces() {
        return ResponseEntity.ok(spaceService.getAllSpaces());
    }

    @GetMapping("/zone/{zoneId}")
    public ResponseEntity<List<SpacesResponseDTO>> getSpacesByZone(@PathVariable UUID zoneId) {
        return ResponseEntity.ok(spaceService.getSpacesByZone(zoneId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpacesResponseDTO> getSpaceById(@PathVariable UUID id) {
        return ResponseEntity.ok(spaceService.getSpaceById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpacesResponseDTO> updateSpace(@PathVariable UUID id,
                                                         @RequestBody SpacesRequestDTO dto,
                                                         HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        return ResponseEntity.ok(spaceService.updateSpace(id, dto, clientIp, clientHostname));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpace(@PathVariable UUID id, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        spaceService.deleteSpace(id, clientIp, clientHostname);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/available")
    public ResponseEntity<List<SpacesResponseDTO>> getAvailableSpaces() {
        List<SpacesResponseDTO> availableSpaces = spaceService.getAvailableSpaces();
        return ResponseEntity.ok(availableSpaces);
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