package ec.edu.espe.ms_clientes.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class VehiculoRequestDto {
    @NotBlank(message = "La placa es obligatoria")
    @Pattern(regexp = "^(?:[A-Z]{3}\\d{4}|[A-Z]{2}\\d{3}[A-Z])$",
            message = "Placa inválida. Formatos: Auto: ABC1234 (3 letras + 4 números) | Moto: AA123A (2 letras + 3 números + 1 letra)")
    private String placa;

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 50)
    private String marca;

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 100)
    private String modelo;

    @NotBlank(message = "El color es obligatorio")
    @Pattern(regexp = "^[\\p{L}\\s-]+$", message = "Color solo letras y guiones (ej: Azul Marino)")
    private String color;

    @NotNull(message = "El año de fabricación es obligatorio")
    @Min(value = 1900)
    @Max(value = 2026)
    private Integer anioFabricacion;

    @NotBlank(message = "La identificación del propietario es obligatoria")
    @Pattern(regexp = "\\d{10}|\\d{13}", message = "Identificación del propietario debe ser cédula o RUC")
    private String identificacionPropietario;
}
