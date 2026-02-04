package ec.edu.espe.ms_clientes.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PersonaRequestDto {
    @NotBlank(message = "La identificación es obligatoria")
    @Size(min = 10, max = 13, message = "La identificación debe tener 10 (cédula) o 13 (RUC) dígitos")
    @Pattern(regexp = "\\d{10}(\\d{3})?", message = "La identificación solo debe contener números")
    private String identificacion;

    @NotBlank(message = "El nombre o razón social es obligatorio")
    @Size(max = 200, message = "El nombre no puede exceder los 200 caracteres")
    @Pattern(regexp = "^[\\p{L}\\s.'’-]+$", message = "El nombre solo puede contener letras y espacios")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    @Size(max = 100, message = "El email no puede exceder los 100 caracteres")
    private String email;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^\\+593\\d{9}$|^09\\d{8}$",
            message = "Teléfono inválido. Use formato: 09XXXXXXXX o +5939XXXXXXXX")
    private String telefono;

    @Size(max = 300, message = "La dirección no puede exceder los 300 caracteres")
    private String direccion;
}
