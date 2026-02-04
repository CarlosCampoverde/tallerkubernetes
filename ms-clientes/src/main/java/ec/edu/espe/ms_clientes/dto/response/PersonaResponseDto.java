package ec.edu.espe.ms_clientes.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class PersonaResponseDto {
    private UUID id;
    private String identificacion;
    private String nombre; //nombre completo PN y razon social PJ
    private String email;
    private String telefono;
    private String direccion;
    private String tipo; //natural - juridica
    private Boolean active; //estado
    private LocalDateTime fechaCreacion; //auditoria
}
