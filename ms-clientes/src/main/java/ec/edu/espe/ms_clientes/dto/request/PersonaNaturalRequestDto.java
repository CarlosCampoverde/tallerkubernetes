package ec.edu.espe.ms_clientes.dto.request;

import ec.edu.espe.ms_clientes.models.Genero;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PersonaNaturalRequestDto extends PersonaRequestDto {
    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 150, message = "El apellido no puede exceder los 150 caracteres")
    @Pattern(regexp = "^[\\p{L}\\s.'’-]+$", message = "El apellido solo puede contener letras y espacios")
    private String apellido;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
    @PastOrPresent(message = "No se permiten fechas futuras")
    private LocalDate fechaNacimiento;

    @NotNull(message = "El género es obligatorio")
    private Genero genero;
}
