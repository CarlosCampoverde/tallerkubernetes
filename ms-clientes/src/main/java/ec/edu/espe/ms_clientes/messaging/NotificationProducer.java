package ec.edu.espe.ms_clientes.messaging;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

    private static final String ENTITY_PERSONA_NATURAL = "PERSONA_NATURAL";
    private static final String ENTITY_PERSONA_JURIDICA = "PERSONA_JURIDICA";
    private static final String ENTITY_VEHICULO_MOTO = "VEHICULO_MOTO";
    private static final String ENTITY_VEHICULO_AUTOMOVIL = "VEHICULO_AUTOMOVIL";
    private static final String ENTITY_VEHICULO = "VEHICULO";

    public static final String SEVERITY_INFO = "INFO";

    public void sendNotification(String action, String entityType, UUID entityId, String message, Map<String, Object> data) {
        NotificationEvent event = NotificationEvent.builder()
                .id(UUID.randomUUID())
                .microservice("microservice-clientes")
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
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());  // Soporte para LocalDateTime

            String jsonPayload = objectMapper.writeValueAsString(event);
            log.debug("Enviando notificación JSON: {}", jsonPayload);

            rabbitTemplate.convertAndSend("Notificaciones.Exchange", "notificaciones", jsonPayload);
            log.info("Notificación enviada correctamente: {}", event);
        } catch (Exception e) {
            log.error("Error al enviar notificación: {}", event, e);
            e.printStackTrace();
        }
    }

    public void sendPersonaNaturalCreated(UUID id, String identificacion, String nombreCompleto, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("personaId", id);
        data.put("identificacion", identificacion);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_CREATE, ENTITY_PERSONA_NATURAL, id,
                "Persona natural creada: " + nombreCompleto + " (" + identificacion + ") desde IP: " + clientIp,
                data);
    }

    public void sendPersonaNaturalUpdated(UUID id, String identificacion, String nombreCompleto, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("personaId", id);
        data.put("identificacion", identificacion);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_UPDATE, ENTITY_PERSONA_NATURAL, id,
                "Persona natural actualizada: " + nombreCompleto + " (" + identificacion + ") desde IP: " + clientIp,
                data);
    }

    public void sendPersonaJuridicaCreated(UUID id, String identificacion, String razonSocial, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("personaId", id);
        data.put("identificacion", identificacion);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_CREATE, ENTITY_PERSONA_JURIDICA, id,
                "Persona jurídica creada: " + razonSocial + " (" + identificacion + ") desde IP: " + clientIp,
                data);
    }

    public void sendPersonaJuridicaUpdated(UUID id, String identificacion, String razonSocial, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("personaId", id);
        data.put("identificacion", identificacion);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_UPDATE, ENTITY_PERSONA_JURIDICA, id,
                "Persona jurídica actualizada: " + razonSocial + " (" + identificacion + ") desde IP: " + clientIp,
                data);
    }

    public void sendPersonaDeleted(UUID id, String identificacion, String nombre, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("personaId", id);
        data.put("identificacion", identificacion);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_DELETE, "PERSONA", id,
                "Persona eliminada: " + nombre + " (" + identificacion + ") desde IP: " + clientIp,
                data);
    }

    public void sendMotoCreated(UUID id, String placa, String marcaModelo, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("vehiculoId", id);
        data.put("placa", placa);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_CREATE, ENTITY_VEHICULO_MOTO, id,
                "Moto creada: " + marcaModelo + " (" + placa + ") desde IP: " + clientIp,
                data);
    }

    public void sendMotoUpdated(UUID id, String placa, String marcaModelo, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("vehiculoId", id);
        data.put("placa", placa);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_UPDATE, ENTITY_VEHICULO_MOTO, id,
                "Moto actualizada: " + marcaModelo + " (" + placa + ") desde IP: " + clientIp,
                data);
    }

    public void sendAutomovilCreated(UUID id, String placa, String marcaModelo, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("vehiculoId", id);
        data.put("placa", placa);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_CREATE, ENTITY_VEHICULO_AUTOMOVIL, id,
                "Automóvil creado: " + marcaModelo + " (" + placa + ") desde IP: " + clientIp,
                data);
    }

    public void sendAutomovilUpdated(UUID id, String placa, String marcaModelo, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("vehiculoId", id);
        data.put("placa", placa);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_UPDATE, ENTITY_VEHICULO_AUTOMOVIL, id,
                "Automóvil actualizado: " + marcaModelo + " (" + placa + ") desde IP: " + clientIp,
                data);
    }

    public void sendVehiculoDeleted(UUID id, String placa, String marcaModelo, String clientIp, String clientHostname) {
        Map<String, Object> data = new HashMap<>();
        data.put("vehiculoId", id);
        data.put("placa", placa);
        data.put("clientIp", clientIp != null ? clientIp : "unknown");
        data.put("clientHostname", clientHostname != null ? clientHostname : "unknown");
        data.put("clientMac", "N/A");

        sendNotification(ACTION_DELETE, ENTITY_VEHICULO, id,
                "Vehículo eliminado: " + marcaModelo + " (" + placa + ") desde IP: " + clientIp,
                data);
    }
}