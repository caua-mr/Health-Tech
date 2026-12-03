package api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import api.dto.EstatisticasDTO;
import api.model.Consulta;
import api.model.StatusConsulta;
import api.repository.ConsultaRepository;
import api.repository.Filtros;

// CAMADA: Service
// RESPONSABILIDADE: agregar as consultas por status e especialidade (aplicação prática).
// REGRAS: nenhuma; só lê as consultas.
// ROTAS ATENDIDAS: GET /estatisticas/consultas.
// SITUAÇÃO: implementada.
@Service
public class EstatisticaService {

    private final ConsultaRepository repository;

    public EstatisticaService(ConsultaRepository repository) {
        this.repository = repository;
    }

    public EstatisticasDTO consultas(LocalDateTime de, LocalDateTime ate) {
        List<Consulta> consultas = repository.findAll(Filtros.consultas(null, null, null, de, ate));
        Map<String, Long> porStatus = consultas.stream().collect(Collectors.groupingBy(
                c -> c.getStatus().name(), TreeMap::new, Collectors.counting()));
        Map<String, Long> porEspecialidade = consultas.stream().collect(Collectors.groupingBy(
                c -> c.getProfissional().getEspecialidade(), TreeMap::new, Collectors.counting()));
        long canceladas = porStatus.getOrDefault(StatusConsulta.CANCELADA.name(), 0L);
        double taxa = consultas.isEmpty() ? 0 : Math.round(canceladas * 1000.0 / consultas.size()) / 10.0;
        return new EstatisticasDTO(consultas.size(), porStatus, porEspecialidade, taxa);
    }
}
