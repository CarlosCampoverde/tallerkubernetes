package ec.edu.espe.ms_clientes.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "moto")
@EqualsAndHashCode(callSuper = false)
@SuperBuilder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Moto extends Vehiculo {
    @Column(nullable = false)
    private Integer cilindraje;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoMoto tipo;

    @Column(name = "tiene_casco")
    private Boolean tieneCasco = false;
}
