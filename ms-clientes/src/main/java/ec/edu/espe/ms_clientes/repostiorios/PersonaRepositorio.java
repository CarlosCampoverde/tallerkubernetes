package ec.edu.espe.ms_clientes.repostiorios;

import ec.edu.espe.ms_clientes.models.Persona;
import ec.edu.espe.ms_clientes.models.PersonaJuridica;
import ec.edu.espe.ms_clientes.models.PersonaNatural;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PersonaRepositorio extends JpaRepository<Persona, UUID> {
    Optional<Persona> findByIdentificacion(String identificacion);
    boolean existsByIdentificacionAndActivoTrue(String identificacion);
    boolean existsByEmailAndActivoTrue(String email);
    boolean existsByTelefonoAndActivoTrue(String telefono);

    Optional<Persona> findByEmail(String email);
    Optional<Persona> findByTelefono(String telefono);

    @Query("SELECT pn FROM PersonaNatural pn WHERE pn.activo=true")
    List<PersonaNatural> findPersonaNaturalActivas();

    @Query("SELECT pj FROM PersonaJuridica pj WHERE pj.activo=true")
    List<PersonaJuridica> findPersonaJuridicaActivas();

    @Query("SELECT p FROM Persona p WHERE LOWER(p.nombre) LIKE LOWER(concat('%', :nombre, '%')) AND p.activo=true")
    List<Persona> findByNombreContainingIgnoreCase(@Param("nombre") String nombre);


}
