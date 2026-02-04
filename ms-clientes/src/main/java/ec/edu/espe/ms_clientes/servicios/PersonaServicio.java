package ec.edu.espe.ms_clientes.servicios;

import ec.edu.espe.ms_clientes.dto.request.PersonaJuridicaRequestDto;
import ec.edu.espe.ms_clientes.dto.request.PersonaNaturalRequestDto;
import ec.edu.espe.ms_clientes.dto.response.PersonaResponseDto;

import java.util.List;
import java.util.UUID;

public interface PersonaServicio {
    PersonaResponseDto crearPersonaNatural(PersonaNaturalRequestDto dto, String clientIp, String clientHostname);
    PersonaResponseDto crearPersonaJuridica(PersonaJuridicaRequestDto dto, String clientIp, String clientHostname);
    PersonaResponseDto actualizarPersonaNatural(UUID id, PersonaNaturalRequestDto dto, String clientIp, String clientHostname);
    PersonaResponseDto actualizarPersonaJuridica(UUID id, PersonaJuridicaRequestDto dto, String clientIp, String clientHostname);
    void eliminarPersona(UUID id, String clientIp, String clientHostname);

    List<PersonaResponseDto> findAllPersona();
    List<PersonaResponseDto> listarPersonasNaturales();
    List<PersonaResponseDto> listarPersonasJuridicas();
    PersonaResponseDto findByIdentificacion(String identificacion);
}
