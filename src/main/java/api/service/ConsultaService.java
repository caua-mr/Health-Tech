package api.service;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.data.domain.Pageable;
import api.dto.PaginaDTO;
import api.dto.StatusFiltro;
import api.repository.Filtros;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import api.dto.ConsultaRequestDTO;
import api.dto.ConsultaResponseDTO;
import api.mapper.ConsultaMapper;
import api.model.Consulta;
import api.model.Paciente;
import api.model.Profissional;
import api.model.StatusConsulta;
import api.repository.ConsultaRepository;
import api.repository.PacienteRepository;
import api.repository.ProfissionalRepository;

// CAMADA: Service
// RESPONSABILIDADE: marcar, listar, buscar, remarcar, cancelar, concluir e remover consultas.
// REGRAS: R1 (profissional sem duas consultas no mesmo horário), R2 (uma consulta
//         agendada por especialidade), R3 (expediente), R4 (2 horas de antecedência
//         para cancelar ou remarcar) e R5 (sem atendimento em feriado, carta C1).
// ROTAS ATENDIDAS: todas as de /consultas em docs/contrato-da-api.md.
// SITUAÇÃO: implementada.
@Service
public class ConsultaService {

    // R4: antecedência mínima para cancelar.
    private static final Duration ANTECEDENCIA_MINIMA = Duration.ofHours(2);

    private final ConsultaRepository repository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ConsultaMapper mapper;
    private final CalendarioService calendario;

    public ConsultaService(ConsultaRepository repository, PacienteRepository pacienteRepository,
                           ProfissionalRepository profissionalRepository, ConsultaMapper mapper,
                           CalendarioService calendario) {
        this.repository = repository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.mapper = mapper;
        this.calendario = calendario;
    }

    @Transactional
    public ConsultaResponseDTO agendar(ConsultaRequestDTO dto) {
        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> new PacienteNaoEncontradoException(dto.pacienteId()));
        Profissional profissional = profissionalRepository.findById(dto.profissionalId())
                .orElseThrow(() -> new ProfissionalNaoEncontradoException(dto.profissionalId()));

        validarMarcacao(paciente, profissional, dto.dataHora(), null);

        Consulta consulta = mapper.toEntity(dto, paciente, profissional);
        return mapper.toResponse(repository.save(consulta));
    }

    public PaginaDTO<ConsultaResponseDTO> listar(StatusFiltro filtro, Long pacienteId, Long profissionalId,
                                                 LocalDateTime de, LocalDateTime ate, Pageable pageable) {
        StatusConsulta status = filtro == null ? null : StatusConsulta.valueOf(filtro.name());
        return PaginaDTO.de(repository.findAll(
                        Filtros.consultas(status, pacienteId, profissionalId, de, ate), pageable)
                .map(mapper::toResponse));
    }

    // Remarcar vale as mesmas regras de marcar. R4 também: senão remarcar driblaria o cancelamento tardio.
    @Transactional
    public ConsultaResponseDTO atualizar(Long id, ConsultaRequestDTO dto) {
        Consulta consulta = buscar(id);
        exigirAgendada(consulta);
        exigirAntecedencia(consulta);
        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> new PacienteNaoEncontradoException(dto.pacienteId()));
        Profissional profissional = profissionalRepository.findById(dto.profissionalId())
                .orElseThrow(() -> new ProfissionalNaoEncontradoException(dto.profissionalId()));
        validarMarcacao(paciente, profissional, dto.dataHora(), id);
        consulta.remarcar(paciente, profissional, dto.dataHora());
        return mapper.toResponse(repository.save(consulta));
    }

    // Só remove consulta CANCELADA: remover uma agendada driblaria R4, e a realizada é histórico.
    @Transactional
    public void remover(Long id) {
        Consulta consulta = buscar(id);
        if (consulta.getStatus() != StatusConsulta.CANCELADA) {
            throw new RegraDeNegocioException("Só uma consulta cancelada pode ser removida");
        }
        repository.delete(consulta);
    }

    public ConsultaResponseDTO buscarPorId(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public ConsultaResponseDTO cancelar(Long id) {
        Consulta consulta = buscar(id);
        exigirAgendada(consulta);
        exigirAntecedencia(consulta);
        consulta.cancelar();
        return mapper.toResponse(repository.save(consulta));
    }

    @Transactional
    public ConsultaResponseDTO concluir(Long id) {
        Consulta consulta = buscar(id);
        exigirAgendada(consulta);
        consulta.concluir();
        return mapper.toResponse(repository.save(consulta));
    }

    // idAtual = null numa consulta nova; na remarcação, é a consulta que não conta como conflito.
    private void validarMarcacao(Paciente paciente, Profissional profissional, LocalDateTime dataHora, Long idAtual) {
        // R3: só dentro do expediente, de 30 em 30 minutos.
        if (!Expediente.diaUtil(dataHora.toLocalDate()) || !Expediente.horarioValido(dataHora.toLocalTime())) {
            throw new RegraDeNegocioException("R3: a clínica atende de segunda a sexta, das 08:00 às 18:00, "
                    + "em horários de 30 em 30 minutos (o último começa às 17:30)");
        }
        // R5: não há atendimento em feriado nacional. Se a BrasilAPI falhar, a marcação segue.
        CalendarioService.Dia dia = calendario.consultar(dataHora.toLocalDate());
        if (dia.feriado() != null) {
            throw new RegraDeNegocioException("R5: a clínica não atende em feriado nacional (" + dia.feriado() + ")");
        }
        // R1: o profissional não pode ter outra consulta agendada nesse horário.
        boolean ocupado = idAtual == null
                ? repository.existsByProfissionalIdAndDataHoraAndStatus(
                        profissional.getId(), dataHora, StatusConsulta.AGENDADA)
                : repository.existsByProfissionalIdAndDataHoraAndStatusAndIdNot(
                        profissional.getId(), dataHora, StatusConsulta.AGENDADA, idAtual);
        if (ocupado) {
            throw new RegraDeNegocioException("R1: o profissional " + profissional.getNome()
                    + " já tem uma consulta agendada nesse horário");
        }
        // R2: o paciente só tem uma consulta agendada por especialidade.
        boolean repetida = idAtual == null
                ? repository.existsByPacienteIdAndProfissionalEspecialidadeIgnoreCaseAndStatus(
                        paciente.getId(), profissional.getEspecialidade(), StatusConsulta.AGENDADA)
                : repository.existsByPacienteIdAndProfissionalEspecialidadeIgnoreCaseAndStatusAndIdNot(
                        paciente.getId(), profissional.getEspecialidade(), StatusConsulta.AGENDADA, idAtual);
        if (repetida) {
            throw new RegraDeNegocioException("R2: o paciente já tem uma consulta agendada em "
                    + profissional.getEspecialidade() + ". Cancele ou espere ela acontecer para marcar outra");
        }
    }

    // R4: faltando menos de 2 horas (ou já passada), não cancela nem remarca.
    private void exigirAntecedencia(Consulta consulta) {
        if (consulta.getDataHora().isBefore(LocalDateTime.now().plus(ANTECEDENCIA_MINIMA))) {
            throw new RegraDeNegocioException(
                    "R4: a consulta só pode ser cancelada ou remarcada com pelo menos 2 horas de antecedência");
        }
    }

    private void exigirAgendada(Consulta consulta) {
        if (!consulta.estaAgendada()) {
            throw new RegraDeNegocioException("A consulta " + consulta.getId() + " não está mais agendada");
        }
    }

    private Consulta buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ConsultaNaoEncontradaException(id));
    }
}
