package ec.edu.espe.ms_clientes.repostiorios;

import ec.edu.espe.ms_clientes.models.Persona;
import ec.edu.espe.ms_clientes.models.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehiculoRepositorio extends JpaRepository<Vehiculo, UUID> {
    boolean existsByPlaca(String placa);
    boolean existsByPlacaAndActivoTrue(String placa);
    Optional<Vehiculo> findByPlaca(String placa);
    List<Vehiculo> findByPropietarioAndActivoTrue(Persona propietario);
}
