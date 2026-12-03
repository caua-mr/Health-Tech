package api.mapper;

import org.springframework.stereotype.Component;
import java.util.List;
import api.dto.ProfissionalRequestDTO;
import api.dto.ProfissionalResponseDTO;
import api.model.Profissional;

// CAMADA: Mapper
// RESPONSABILIDADE: converter Profissional em DTO e DTO em Profissional.
// SITUAÇÃO: implementada.
@Component
public class ProfissionalMapper {

    public Profissional toEntity(ProfissionalRequestDTO dto) {
        return new Profissional(dto.nome(), dto.especialidade(), dto.registroProfissional());
    }

    public void updateEntity(Profissional profissional, ProfissionalRequestDTO dto) {
        profissional.atualizar(dto.nome(), dto.especialidade(), dto.registroProfissional());
    }

    public ProfissionalResponseDTO toResponse(Profissional profissional) {
        return new ProfissionalResponseDTO(profissional.getId(), profissional.getNome(), profissional.getEspecialidade(), profissional.getRegistroProfissional());
    }

    public List<ProfissionalResponseDTO> toResponseList(List<Profissional> lista) {
        return lista.stream().map(this::toResponse).toList();
    }
}
