package api.client;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// CAMADA: Client
// RESPONSABILIDADE: buscar os feriados nacionais na BrasilAPI (carta C1).
//                   Se o serviço falhar, devolve vazio e a API continua funcionando.
// SITUAÇÃO: implementada.
@Component
public class FeriadoClient {

    private static final Logger log = LoggerFactory.getLogger(FeriadoClient.class);

    private final RestClient restClient;

    // Os feriados de um ano não mudam: guarda a resposta para não chamar de novo.
    private final Map<Integer, List<FeriadoDTO>> cache = new ConcurrentHashMap<>();

    public FeriadoClient(RestClient.Builder builder, @Value("${feriados.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    // Optional vazio = não foi possível consultar. Falhas não vão para o cache.
    public Optional<List<FeriadoDTO>> buscarPorAno(int ano) {
        List<FeriadoDTO> guardados = cache.get(ano);
        if (guardados != null) {
            return Optional.of(guardados);
        }
        try {
            FeriadoDTO[] resposta = restClient.get()
                    .uri("/api/feriados/v1/{ano}", ano)
                    .retrieve()
                    .body(FeriadoDTO[].class);
            if (resposta == null) {
                log.warn("BrasilAPI respondeu sem corpo para o ano {}", ano);
                return Optional.empty();
            }
            List<FeriadoDTO> feriados = List.of(resposta);
            cache.put(ano, feriados);
            return Optional.of(feriados);
        } catch (RestClientException e) {
            log.warn("Não foi possível consultar os feriados de {}: {}", ano, e.getMessage());
            return Optional.empty();
        }
    }
}
