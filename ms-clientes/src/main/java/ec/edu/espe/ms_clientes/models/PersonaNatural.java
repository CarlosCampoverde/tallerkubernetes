package ec.edu.espe.ms_clientes.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "persona_natural")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper=true)
@SuperBuilder
public class PersonaNatural extends Persona{
    @Column(nullable = false)
    private String apellido;

    @Column(length = 1, nullable = false)
    @Enumerated(EnumType.STRING)
    private Genero genero;

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @Override
    public boolean validarIdentificacion(){
        String cedula = this.getIdentificacion();

        // 1. Validaciones básicas
        if (cedula == null || cedula.length() != 10 || !cedula.matches("\\d{10}")) {
            return false;
        }

        // 2. Provincia (01-24) + Islas Galápagos (código 20, 21, 22, etc.)
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < 1 || provincia > 24) {
            return false;
        }

        // 3. Tercer dígito: para cédula debe ser < 6
        int tercerDigito = Character.getNumericValue(cedula.charAt(2));
        if (tercerDigito > 5) {
            return false;
        }

        // 4. Algoritmo módulo 10 CORRECTO (sin restar 9)
        int suma = 0;
        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};

        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(cedula.charAt(i));
            int producto = digito * coeficientes[i];
            suma += (producto > 9) ? producto - 9 : producto;  // Esta línea SÍ va
        }

        int verificadorCalculado = (suma % 10 == 0) ? 0 : 10 - (suma % 10);
        int verificadorReal = Character.getNumericValue(cedula.charAt(9));

        return verificadorCalculado == verificadorReal;
    }
}