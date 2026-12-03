package api.service;

import org.springframework.data.domain.Pageable;
import api.dto.PaginaDTO;
import api.repository.Filtros;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import api.dto.ProfissionalRequestDTO;
import api.dto.ProfissionalResponseDTO;
import api.mapper.ProfissionalMapper;
import api.model.Profissional;
import api.repository.ConsultaRepository;
import api.repository.ProfissionalRepository;

// CAMADA: Service
// RESPONSABILIDADE: cadastro de profissionais. Recusa registro repetido e
//                   não remove quem já tem consultas.
// REGRAS: nenhuma das R1 a R5 (a especialidade é usada pela R2, no ConsultaService).
// ROTAS ATENDIDAS: POST, GET, GET /{id}, PUT /{id} e DELETE /{id} de /profissionais.
// SITUAÇÃO: implementada.
@Service
public class ProfissionalService {

    private final ProfissionalRepository repository;
    private final ConsultaRepository consultaRepository;
    private final ProfissionalMapper mapper;

    public ProfissionalService(ProfissionalRepository repository, ConsultaRepository consultaRepository,
                               ProfissionalMapper mapper) {
        this.repository = repository;
        this.consultaRepository = consultaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ProfissionalResponseDTO criar(ProfissionalRequestDTO dto) {
        if (repository.existsByRegistroProfissional(dto.registroProfissional())) {
            throw new RegraDeNegocioException("Já existe um profissional com o registro " + dto.registroProfissional());
        }
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    public PaginaDTO<ProfissionalResponseDTO> listar(String nome, String especialidade, Pageable pageable) {
        return PaginaDTO.de(repository.findAll(Filtros.profissionais(nome, especialidade), pageable)
                .map(mapper::toResponse));
    }

    public ProfissionalResponseDTO buscarPorId(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public ProfissionalResponseDTO atualizar(Long id, ProfissionalRequestDTO dto) {
        Profissional profissional = buscar(id);
        if (repository.existsByRegistroProfissionalAndIdNot(dto.registroProfissional(), id)) {
            throw new RegraDeNegocioException("Já existe um profissional com o registro " + dto.registroProfissional());
        }
        mapper.updateEntity(profissional, dto);
        return mapper.toResponse(repository.save(profissional));
    }

    @Transactional
    public void remover(Long id) {
        Profissional profissional = buscar(id);
        if (consultaRepository.existsByProfissionalId(id)) {
            throw new RegraDeNegocioException("O profissional " + id + " tem consultas registradas e não pode ser removido");
        }
        repository.delete(profissional);
    }

    private Profissional buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProfissionalNaoEncontradoException(id));
    }
}
