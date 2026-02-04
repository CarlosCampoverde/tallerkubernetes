package ec.edu.espe.ms_clientes.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "automovil")
@EqualsAndHashCode(callSuper = false)
@SuperBuilder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Automovil extends Vehiculo {
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoCombustible tipoCombustible;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoAutomovil tipo;

    @Column
    private Float cilindraje;

    @Column
    private Integer numPuertas;

    @Column
    @Enumerated(EnumType.STRING)
    private Traccion traccion;
}
