package ec.edu.espe.zone_core.zone_core.controllers;

import ec.edu.espe.zone_core.zone_core.dto.SpacesResponseDTO;
import ec.edu.espe.zone_core.zone_core.dto.ZoneRequestDTO;
import ec.edu.espe.zone_core.zone_core.dto.ZoneResponseDTO;
import ec.edu.espe.zone_core.zone_core.services.SpaceService;
import ec.edu.espe.zone_core.zone_core.services.ZoneService;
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
@RequestMapping("/api/zones")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @PostMapping
    public ResponseEntity<ZoneResponseDTO> createZone(@RequestBody ZoneRequestDTO dto, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(zoneService.createZone(dto, clientIp, clientHostname));
    }

    @GetMapping
    public ResponseEntity<List<ZoneResponseDTO>> getAllZones() {
        return ResponseEntity.ok(zoneService.getAllZones());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ZoneResponseDTO> getZoneById(@PathVariable UUID id) {
        return ResponseEntity.ok(zoneService.getZoneById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ZoneResponseDTO> updateZone(@PathVariable UUID id,
                                                      @RequestBody ZoneRequestDTO dto,
                                                      HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        return ResponseEntity.ok(zoneService.updateZone(id, dto, clientIp, clientHostname));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteZone(@PathVariable UUID id, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String clientHostname = getClientHostname(request);
        zoneService.deleteZoneById(id, clientIp, clientHostname);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{zoneId}/spaces/available")
    public ResponseEntity<List<SpacesResponseDTO>> getAvailableSpacesByZone(@PathVariable UUID zoneId) {
        List<SpacesResponseDTO> spaces = zoneService.getAvailableSpacesByZone(zoneId);
        if (spaces.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(spaces);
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