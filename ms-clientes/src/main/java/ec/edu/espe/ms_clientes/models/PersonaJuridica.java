package ec.edu.espe.ms_clientes.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "persona_juridica")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class PersonaJuridica extends Persona{
    @Column(nullable = false, unique = true)
    private String razonSocial;

    @Column(nullable = false)
    private String representanteLegal;

    @Column(nullable = false)
    private String direccionLegal;

    public boolean validarIdentificacion(){
        String ruc = this.getIdentificacion();

        if (ruc == null || ruc.length() != 13 || !ruc.matches("\\d{13}")) {
            return false;
        }

        String terceros = ruc.substring(0, 3);
        int tercerDigito = Character.getNumericValue(ruc.charAt(2));

        // Caso 1: RUC Persona Natural (tercer dígito < 6) → últimos 3 dígitos > 000
        if (tercerDigito < 6) {
            String establecimiento = ruc.substring(10);
            if ("000".equals(establecimiento)) return false;

            // Validar que los primeros 10 sean cédula válida
            PersonaNatural temp = new PersonaNatural();
            temp.setIdentificacion(ruc.substring(0, 10));
            return temp.validarIdentificacion();
        }

        // Caso 2: RUC Persona Jurídica (termina en 9)
        if (tercerDigito == 9) {
            int[] coeficientes = {4,3,2,7,6,5,4,3,2};
            int suma = 0;
            for (int i = 0; i < 9; i++) {
                suma += (ruc.charAt(i) - '0') * coeficientes[i];
            }
            int verificador = (11 - (suma % 11)) % 11;
            if (verificador == 10) verificador = 0;
            return (ruc.charAt(9) - '0') == verificador;
        }

        // Caso 3: RUC Sociedad Pública (termina en 6)
        if (tercerDigito == 6) {
            int suma = 0;
            int[] coeficientes = {3,2,7,6,5,4,3,2};
            for (int i = 0; i < 8; i++) {
                suma += (ruc.charAt(i) - '0') * coeficientes[i];
            }
            int verificador = (11 - (suma % 11)) % 11;
            return (ruc.charAt(8) - '0') == verificador && ruc.endsWith("0001");
        }

        return false;
    }
}
