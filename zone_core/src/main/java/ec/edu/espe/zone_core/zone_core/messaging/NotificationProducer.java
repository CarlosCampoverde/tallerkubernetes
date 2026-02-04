package ec.edu.espe.zone_core.zone_core.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    private static final String ACTION_CREATE = "create";
    private static final String ACTION_UPDATE = "update";
    private static final String ACTION_DELETE = "delete";

    private static final String ENTITY_ZONE = "ZONE";
    private static final String ENTITY_SPACE = "SPACE";

    public static final String SEVERITY_INFO = "INFO";
    public static final String SEVERITY_WARN = "WARN";

    public static final String IP_CLIENT = "IP_CLIENT";

    public void sendNotification(String action, String entityType, UUID entityId, String message, Map<String, Object> data) {
        NotificationEvent event = NotificationEvent.builder()
                .id(UUID.randomUUID())
                .microservice("microservice-zones")
                .entityType(entityType)
                .entityId(entityId)
                .message(message)
                .action(action)
                .timestamp(LocalDateTime.now())
                .data(data != null ? data : new HashMap<>())
                .severity(SEVERITY_INFO)
                .clientIp((String) data.getOrDefault("clientIp", "unknown"))
                .clientHostname((String) data.getOrDefault("clientHostname", "unknown"))
                .clientMac((String) data.getOrDefault("clientMac", "N/A"))
                .build();

        try {
            log.debug("Enviando notificacion: {}", event);

            rabbitTemplate.convertAndSend(
                    "Notificaciones.Exchange",
                    "notificaciones",
                    event
                    );

            log.info("Enviando notificacion: {}", event, action);
        } catch (Exception e) {
            log.error("Error al enviar notificacion: {}", event, action, e.getMessage());
        }
    }

    public void sendSpaceCreated(UUID spaceId, String spaceCode, UUID zoneId, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("spaceId", spaceId);
        data.put("zoneId", zoneId);data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_CREATE, ENTITY_SPACE, spaceId, "Espacio creado: " + spaceCode + " desde IP: " + clientIp, data);
    }

    public void sendSpaceUpdated(UUID spaceId, String spaceCode, UUID zoneId, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("spaceId", spaceId);
        data.put("zoneId", zoneId);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_UPDATE, ENTITY_SPACE, spaceId, "Espacio actualizado: " + spaceCode + " desde IP: " + clientIp, data);
    }

    public void sendSpaceDeleted(UUID spaceId, String spaceCode, UUID zoneId, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("spaceId", spaceId);
        data.put("zoneId", zoneId);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_DELETE, ENTITY_SPACE, spaceId, "Espacio eliminado: " + spaceCode + " desde IP: " + clientIp, data);
    }

    public void sendZoneCreated(UUID zoneId, String zoneName, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("zoneId", zoneId);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_CREATE, ENTITY_ZONE, zoneId, "Zona creada: " + zoneName + " desde IP: " + clientIp, data);
    }

    public void sendZoneUpdated(UUID zoneId, String zoneName, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("zoneId", zoneId);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_UPDATE, ENTITY_ZONE, zoneId, "Zona actualizada: " + zoneName + " desde IP: " + clientIp, data);
    }

    public void sendZoneDeleted(UUID zoneId, String zoneName, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("zoneId", zoneId);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_DELETE, ENTITY_ZONE, zoneId, "Zona eliminada: " + zoneName + " desde IP: " + clientIp, data);
    }
}
