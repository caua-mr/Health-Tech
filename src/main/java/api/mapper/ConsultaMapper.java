package api.mapper;

import org.springframework.stereotype.Component;
import java.util.List;
import api.dto.ConsultaRequestDTO;
import api.dto.ConsultaResponseDTO;
import api.model.Consulta;
import api.model.Paciente;
import api.model.Profissional;

// CAMADA: Mapper
// RESPONSABILIDADE: converter Consulta em DTO e montar a entidade nova.
// SITUAÇÃO: implementada.
@Component
public class ConsultaMapper {

    private final PacienteMapper pacienteMapper;
    private final ProfissionalMapper profissionalMapper;

    public ConsultaMapper(PacienteMapper pacienteMapper, ProfissionalMapper profissionalMapper) {
        this.pacienteMapper = pacienteMapper;
        this.profissionalMapper = profissionalMapper;
    }

    // O Service busca paciente e profissional pelo id e entrega prontos.
    public Consulta toEntity(ConsultaRequestDTO dto, Paciente paciente, Profissional profissional) {
        return new Consulta(paciente, profissional, dto.dataHora());
    }

    public ConsultaResponseDTO toResponse(Consulta consulta) {
        return new ConsultaResponseDTO(
                consulta.getId(),
                pacienteMapper.toResponse(consulta.getPaciente()),
                profissionalMapper.toResponse(consulta.getProfissional()),
                consulta.getDataHora(),
                consulta.getStatus().name());
    }

    public List<ConsultaResponseDTO> toResponseList(List<Consulta> consultas) {
        return consultas.stream().map(this::toResponse).toList();
    }
}
