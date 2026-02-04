package ec.edu.espe.ms_clientes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PersonaJuridicaRequestDto extends PersonaRequestDto{
    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 300, message = "La razón social no puede exceder los 300 caracteres")
    @Pattern(regexp = "^[\\p{L}0-9\\s.,&'’()-]+$",
            message = "Razón social contiene caracteres no permitidos")
    private String razonSocial;

    @NotBlank(message = "El representante legal es obligatorio")
    @Size(max = 200, message = "El nombre del representante no puede exceder 200 caracteres")
    @Pattern(regexp = "^[\\p{L}\\s.'’-]+$", message = "Nombre del representante solo letras y espacios")
    private String representanteLegal;

    @NotBlank(message = "La dirección legal es obligatoria")
    @Size(max = 300, message = "La dirección legal no puede exceder los 300 caracteres")
    private String direccionLegal;
}
