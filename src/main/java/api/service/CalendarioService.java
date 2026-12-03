package api.service;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import api.client.FeriadoClient;
import api.client.FeriadoDTO;

// CAMADA: Service
// RESPONSABILIDADE: dizer se uma data é feriado nacional (carta C1). A fonte
//                   principal é a BrasilAPI; se ela falhar, usa a tabela local
//                   dos feriados de data fixa (fallback), e a API segue no ar.
// REGRAS: dá à R5 (sem atendimento em feriado) o feriado de cada dia.
// SITUAÇÃO: implementada.
@Service
public class CalendarioService {

    public static final String FONTE_BRASILAPI = "BrasilAPI";
    public static final String FONTE_LOCAL = "Tabela local de feriados fixos (BrasilAPI indisponível)";

    // verificado = true só quando a BrasilAPI respondeu. feriado = null: não é feriado.
    // fonte: de onde veio a resposta, para o cliente saber se pode confiar 100%.
    public record Dia(boolean verificado, String feriado, String fonte) {
    }

    // Fallback: os feriados nacionais que caem sempre no mesmo dia. Os móveis
    // (Carnaval, Sexta-feira Santa, Corpus Christi) só a BrasilAPI informa.
    private static final Map<MonthDay, String> FERIADOS_FIXOS = Map.of(
            MonthDay.of(1, 1), "Confraternização mundial",
            MonthDay.of(4, 21), "Tiradentes",
            MonthDay.of(5, 1), "Dia do trabalho",
            MonthDay.of(9, 7), "Independência do Brasil",
            MonthDay.of(10, 12), "Nossa Senhora Aparecida",
            MonthDay.of(11, 2), "Finados",
            MonthDay.of(11, 15), "Proclamação da República",
            MonthDay.of(11, 20), "Dia Nacional de Zumbi e da Consciência Negra",
            MonthDay.of(12, 25), "Natal");

    private final FeriadoClient client;

    public CalendarioService(FeriadoClient client) {
        this.client = client;
    }

    public Dia consultar(LocalDate data) {
        Optional<List<FeriadoDTO>> feriados = client.buscarPorAno(data.getYear());
        if (feriados.isEmpty()) {
            // A BrasilAPI falhou (timeout, erro ou fora do ar): cai para a tabela local.
            return new Dia(false, FERIADOS_FIXOS.get(MonthDay.from(data)), FONTE_LOCAL);
        }
        String nome = feriados.get().stream()
                .filter(f -> data.equals(f.date()))
                .map(FeriadoDTO::name)
                .findFirst()
                .orElse(null);
        return new Dia(true, nome, FONTE_BRASILAPI);
    }
}
