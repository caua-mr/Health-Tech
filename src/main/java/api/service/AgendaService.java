package api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import api.dto.HorariosLivresDTO;
import api.mapper.ProfissionalMapper;
import api.model.Profissional;
import api.model.StatusConsulta;
import api.repository.ConsultaRepository;
import api.repository.ProfissionalRepository;

// CAMADA: Service
// RESPONSABILIDADE: horários livres: junta a agenda da clínica com os feriados.
// SITUAÇÃO: implementada.
@Service
public class AgendaService {

    private final ProfissionalRepository profissionalRepository;
    private final ConsultaRepository consultaRepository;
    private final ProfissionalMapper mapper;
    private final CalendarioService calendario;

    public AgendaService(ProfissionalRepository profissionalRepository, ConsultaRepository consultaRepository,
                         ProfissionalMapper mapper, CalendarioService calendario) {
        this.profissionalRepository = profissionalRepository;
        this.consultaRepository = consultaRepository;
        this.mapper = mapper;
        this.calendario = calendario;
    }

    public HorariosLivresDTO horariosLivres(Long profissionalId, LocalDate data) {
        Profissional profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(() -> new ProfissionalNaoEncontradoException(profissionalId));
        CalendarioService.Dia dia = calendario.consultar(data);
        boolean aberta = Expediente.diaUtil(data) && dia.feriado() == null;

        List<LocalTime> livres = !aberta ? List.of() : Expediente.horarios().stream()
                .filter(hora -> data.atTime(hora).isAfter(LocalDateTime.now()))
                .filter(hora -> !consultaRepository.existsByProfissionalIdAndDataHoraAndStatus(
                        profissionalId, data.atTime(hora), StatusConsulta.AGENDADA))
                .toList();

        return new HorariosLivresDTO(mapper.toResponse(profissional), data, aberta, dia.feriado(),
                dia.verificado(), livres);
    }
}
