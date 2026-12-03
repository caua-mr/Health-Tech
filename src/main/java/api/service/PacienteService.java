package api.service;

import org.springframework.data.domain.Pageable;
import api.dto.PaginaDTO;
import api.repository.Filtros;
import api.repository.ConsultaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import api.dto.PacienteRequestDTO;
import api.dto.PacienteResponseDTO;
import api.mapper.PacienteMapper;
import api.model.Paciente;
import api.repository.PacienteRepository;

// CAMADA: Service
// RESPONSABILIDADE: cadastro e consulta de pacientes. Não remove quem já tem consultas.
// REGRAS: nenhuma das R1 a R5 (o paciente é usado pela R2, no ConsultaService).
// ROTAS ATENDIDAS: todas as de /pacientes em docs/contrato-da-api.md.
// SITUAÇÃO: implementada.
@Service
public class PacienteService {

    private final PacienteRepository repository;
    private final ConsultaRepository consultaRepository;
    private final PacienteMapper mapper;

    public PacienteService(PacienteRepository repository, ConsultaRepository consultaRepository,
                           PacienteMapper mapper) {
        this.repository = repository;
        this.consultaRepository = consultaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public PacienteResponseDTO criar(PacienteRequestDTO dto) {
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    public PaginaDTO<PacienteResponseDTO> listar(String nome, String email, Pageable pageable) {
        return PaginaDTO.de(repository.findAll(Filtros.pacientes(nome, email), pageable)
                .map(mapper::toResponse));
    }

    public PacienteResponseDTO buscarPorId(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public PacienteResponseDTO atualizar(Long id, PacienteRequestDTO dto) {
        Paciente paciente = buscar(id);
        mapper.updateEntity(paciente, dto);
        return mapper.toResponse(repository.save(paciente));
    }

    @Transactional
    public void remover(Long id) {
        Paciente paciente = buscar(id);
        if (consultaRepository.existsByPacienteId(id)) {
            throw new RegraDeNegocioException("O paciente " + id + " tem consultas registradas e não pode ser removido");
        }
        repository.delete(paciente);
    }

    private Paciente buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new PacienteNaoEncontradoException(id));
    }
}
