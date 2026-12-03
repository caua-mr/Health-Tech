package api.mapper;

import org.springframework.stereotype.Component;
import java.util.List;
import api.dto.PacienteRequestDTO;
import api.dto.PacienteResponseDTO;
import api.model.Paciente;

// CAMADA: Mapper
// RESPONSABILIDADE: converter Paciente em DTO e DTO em Paciente.
// SITUAÇÃO: implementada.
@Component
public class PacienteMapper {

    public Paciente toEntity(PacienteRequestDTO dto) {
        return new Paciente(dto.nome(), dto.email(), dto.telefone());
    }

    public void updateEntity(Paciente paciente, PacienteRequestDTO dto) {
        paciente.atualizar(dto.nome(), dto.email(), dto.telefone());
    }

    public PacienteResponseDTO toResponse(Paciente paciente) {
        return new PacienteResponseDTO(paciente.getId(), paciente.getNome(), paciente.getEmail(), paciente.getTelefone());
    }

    public List<PacienteResponseDTO> toResponseList(List<Paciente> lista) {
        return lista.stream().map(this::toResponse).toList();
    }
}
