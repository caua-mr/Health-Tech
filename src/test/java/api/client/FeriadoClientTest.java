package api.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

// Carta C1, critério "falha tratada sem derrubar a aplicação": com a BrasilAPI
// inalcançável, o FeriadoClient não lança exceção, só devolve Optional vazio.
class FeriadoClientTest {

    @Test
    void servicoForaDoArDevolveVazioSemLancarExcecao() {
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory();
        fabrica.setReadTimeout(Duration.ofSeconds(2));
        // Porta 9 (discard): ninguém escuta nela, a conexão é recusada na hora.
        FeriadoClient client = new FeriadoClient(RestClient.builder().requestFactory(fabrica), "http://localhost:9");

        assertThat(client.buscarPorAno(2027)).isEmpty();
    }
}
