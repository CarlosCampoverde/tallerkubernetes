package ec.edu.espe.ms_clientes.dto.mapper;

import ec.edu.espe.ms_clientes.dto.request.PersonaJuridicaRequestDto;
import ec.edu.espe.ms_clientes.dto.request.PersonaNaturalRequestDto;
import ec.edu.espe.ms_clientes.dto.response.PersonaResponseDto;
import ec.edu.espe.ms_clientes.models.Persona;
import ec.edu.espe.ms_clientes.models.PersonaJuridica;
import ec.edu.espe.ms_clientes.models.PersonaNatural;
import org.springframework.stereotype.Component;

@Component
public class PersonaMapper {
    public static PersonaNatural toEntity(PersonaNaturalRequestDto dto) {
        if (dto == null) return null;

        return PersonaNatural.builder()
                .identificacion(dto.getIdentificacion())
                .nombre(dto.getNombre())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .apellido(dto.getApellido())
                .fechaNacimiento(dto.getFechaNacimiento())
                .genero(dto.getGenero())
                .build();
    }

    public PersonaJuridica toEntity(PersonaJuridicaRequestDto dto) {
        if (dto == null) return null;

        return PersonaJuridica.builder()
                .identificacion(dto.getIdentificacion())
                .nombre(dto.getNombre()) // nombre comercial opcional
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .razonSocial(dto.getRazonSocial())
                .representanteLegal(dto.getRepresentanteLegal())
                .direccionLegal(dto.getDireccionLegal())
                .build();
    }

    public PersonaResponseDto toDto(Persona persona) {
        if (persona == null) return null;

        String nombreCompleto = persona instanceof PersonaNatural
                ? ((PersonaNatural) persona).getNombre() + " " + ((PersonaNatural) persona).getApellido()
                : ((PersonaJuridica) persona).getRazonSocial();

        String tipo = determinarTipo(persona);

        return PersonaResponseDto.builder()
                .id(persona.getId())
                .identificacion(persona.getIdentificacion())
                .nombre(nombreCompleto)
                .email(persona.getEmail())
                .telefono(persona.getTelefono())
                .direccion(persona.getDireccion())
                .tipo(tipo)
                .active(persona.getActivo())
                .fechaCreacion(persona.getFechaCreacion())
                .build();
    }

    private String determinarTipo(Persona persona) {
        if (persona instanceof PersonaNatural) return "NATURAL";
        if (persona instanceof PersonaJuridica) return "JURIDICA";
        return null;
    }
}
