package api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import api.client.FeriadoClient;
import api.client.FeriadoDTO;

// CAMADA: Service
// RESPONSABILIDADE: dizer se uma data é feriado, com os dados da BrasilAPI.
// SITUAÇÃO: implementada.
@Service
public class CalendarioService {

    // verificado = false significa que o serviço externo não respondeu. feriado = null: não é feriado.
    public record Dia(boolean verificado, String feriado) {
    }

    private final FeriadoClient client;

    public CalendarioService(FeriadoClient client) {
        this.client = client;
    }

    public Dia consultar(LocalDate data) {
        Optional<List<FeriadoDTO>> feriados = client.buscarPorAno(data.getYear());
        if (feriados.isEmpty()) {
            return new Dia(false, null);
        }
        String nome = feriados.get().stream()
                .filter(f -> data.equals(f.date()))
                .map(FeriadoDTO::name)
                .findFirst()
                .orElse(null);
        return new Dia(true, nome);
    }
}
