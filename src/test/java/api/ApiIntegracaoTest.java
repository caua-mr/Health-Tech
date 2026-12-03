package api;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import api.client.FeriadoClient;
import api.client.FeriadoDTO;
import api.model.Consulta;
import api.model.Paciente;
import api.model.Profissional;
import api.repository.ConsultaRepository;
import api.repository.PacienteRepository;
import api.repository.ProfissionalRepository;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

// Testes de ponta a ponta: cada requisição passa por Controller -> Service ->
// Repository -> PostgreSQL de verdade (embutido, com as migrations V1 a V3).
// A BrasilAPI é trocada por um dublê (@MockitoBean) para o teste não depender
// da internet; o FeriadoClient real é testado à parte, em FeriadoClientTest.
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracaoTest {

    // Segunda-feira útil, terça-feira feriado (7 de setembro) e um sábado, todos no futuro.
    private static final String SEGUNDA = "2027-09-06";
    private static final String FERIADO = "2027-09-07";
    private static final String SABADO = "2027-09-11";
    private static final String SEXTA_SANTA = "2027-03-26";

    private static final EmbeddedPostgres POSTGRES = iniciarPostgres();

    private static EmbeddedPostgres iniciarPostgres() {
        try {
            return EmbeddedPostgres.builder().start();
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível subir o PostgreSQL embutido", e);
        }
    }

    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "postgres");
        registry.add("spring.jpa.show-sql", () -> "false");
    }

    @AfterAll
    static void pararPostgres() throws IOException {
        POSTGRES.close();
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @MockitoBean
    private FeriadoClient feriadoClient;

    @BeforeEach
    void limparBanco() {
        consultaRepository.deleteAll();
        pacienteRepository.deleteAll();
        profissionalRepository.deleteAll();
        // Por padrão a BrasilAPI "responde": 7 de setembro e Sexta-feira Santa.
        when(feriadoClient.buscarPorAno(anyInt())).thenReturn(Optional.of(List.of(
                new FeriadoDTO(LocalDate.parse(FERIADO), "Independência do Brasil"),
                new FeriadoDTO(LocalDate.parse(SEXTA_SANTA), "Sexta-feira Santa"))));
    }

    // ------------------------------------------------------------ API simples (400 e 404)

    @Test
    void profissionalPostGetEGetPorId() throws Exception {
        long id = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 48213");

        mvc.perform(get("/profissionais/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Dra. Helena Martins"));

        mvc.perform(get("/profissionais").param("especialidade", "cardio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.conteudo[0].registroProfissional").value("CRM-SC 48213"));
    }

    @Test
    void campoInvalidoDa400ComALista() throws Exception {
        enviar(post("/pacientes"), "{\"nome\": \"\", \"email\": \"nao-e-email\", \"telefone\": \"12\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.length()").value(3))
                .andExpect(jsonPath("$.campos[*].campo", contains("email", "nome", "telefone")));
    }

    @Test
    void idQueNaoExisteDa404() throws Exception {
        mvc.perform(get("/profissionais/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Profissional não encontrado: 999"));
        mvc.perform(get("/pacientes/999")).andExpect(status().isNotFound());
        mvc.perform(get("/consultas/999")).andExpect(status().isNotFound());
    }

    @Test
    void registroRepetidoDa400() throws Exception {
        profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 48213");
        enviar(post("/profissionais"), profissionalJson("Outro", "Cardiologia", "CRM-SC 48213"))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------ regras de negócio

    @Test
    void r1ProfissionalNaoTemDuasConsultasNoMesmoHorario() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");
        long ana = paciente("Ana Souza");

        marcar(marcos, cardio, SEGUNDA + "T09:30:00").andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AGENDADA"));
        marcar(ana, cardio, SEGUNDA + "T09:30:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R1")));
    }

    @Test
    void r2PacienteSoTemUmaConsultaPorEspecialidade() throws Exception {
        long cardio1 = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long cardio2 = profissional("Dr. Paulo Lima", "Cardiologia", "CRM-SC 2");
        long nutri = profissional("Carla Nunes", "Nutrição", "CRN-10 3");
        long marcos = paciente("Marcos Oliveira");

        long primeira = id(marcar(marcos, cardio1, SEGUNDA + "T09:30:00").andExpect(status().isCreated()));
        marcar(marcos, cardio2, SEGUNDA + "T10:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R2")));
        marcar(marcos, nutri, SEGUNDA + "T10:00:00").andExpect(status().isCreated());

        // Cancelada a primeira, a especialidade volta a ficar livre.
        mvc.perform(put("/consultas/{id}/cancelar", primeira))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
        marcar(marcos, cardio2, SEGUNDA + "T10:30:00").andExpect(status().isCreated());
    }

    @Test
    void r3SoNoExpedienteDe30Em30Minutos() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");

        marcar(marcos, cardio, SABADO + "T09:00:00").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R3")));
        marcar(marcos, cardio, SEGUNDA + "T09:15:00").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R3")));
        marcar(marcos, cardio, SEGUNDA + "T18:00:00").andExpect(status().isBadRequest());
        marcar(marcos, cardio, SEGUNDA + "T17:30:00").andExpect(status().isCreated());
    }

    @Test
    void r4CancelarOuRemarcarExige2HorasDeAntecedencia() throws Exception {
        Profissional cardio = profissionalRepository.save(new Profissional("Dra. Helena", "Cardiologia", "CRM-SC 1"));
        Paciente marcos = pacienteRepository.save(new Paciente("Marcos", "marcos@email.com", "48991234567"));
        // Gravada direto no banco: daqui a 1 hora (pela API, a R3 talvez barrasse esse horário).
        Consulta emUmaHora = consultaRepository.save(new Consulta(marcos, cardio, LocalDateTime.now().plusHours(1)));

        mvc.perform(put("/consultas/{id}/cancelar", emUmaHora.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R4")));
        enviar(put("/consultas/{id}", emUmaHora.getId()), consultaJson(marcos.getId(), cardio.getId(), SEGUNDA + "T08:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R4")));
    }

    @Test
    void remarcarTrocaOHorarioEMantemAsRegras() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");
        long ana = paciente("Ana Souza");
        long consulta = id(marcar(marcos, cardio, SEGUNDA + "T09:00:00"));
        marcar(ana, cardio, SEGUNDA + "T11:00:00").andExpect(status().isCreated());

        // Remarcar para o mesmo horário dela não conflita com ela mesma.
        enviar(put("/consultas/{id}", consulta), consultaJson(marcos, cardio, SEGUNDA + "T09:00:00"))
                .andExpect(status().isOk());
        // Para o horário da Ana, a R1 barra.
        enviar(put("/consultas/{id}", consulta), consultaJson(marcos, cardio, SEGUNDA + "T11:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R1")));
        enviar(put("/consultas/{id}", consulta), consultaJson(marcos, cardio, SEGUNDA + "T14:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataHora").value(SEGUNDA + "T14:00:00"));
    }

    @Test
    void concluirERemover() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");
        long consulta = id(marcar(marcos, cardio, SEGUNDA + "T09:00:00"));

        mvc.perform(delete("/consultas/{id}", consulta)).andExpect(status().isBadRequest());
        mvc.perform(delete("/pacientes/{id}", marcos)).andExpect(status().isBadRequest());
        mvc.perform(delete("/profissionais/{id}", cardio)).andExpect(status().isBadRequest());

        mvc.perform(put("/consultas/{id}/concluir", consulta))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REALIZADA"));
        mvc.perform(put("/consultas/{id}/cancelar", consulta)).andExpect(status().isBadRequest());

        long outra = id(marcar(marcos, cardio, SEGUNDA + "T10:00:00"));
        mvc.perform(put("/consultas/{id}/cancelar", outra)).andExpect(status().isOk());
        mvc.perform(delete("/consultas/{id}", outra)).andExpect(status().isNoContent());
    }

    // ------------------------------------------------------------ carta C1: BrasilAPI

    @Test
    void r5FeriadoDaBrasilApiBarraAMarcacao() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");

        marcar(marcos, cardio, FERIADO + "T09:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("R5: a clínica não atende em feriado nacional (Independência do Brasil)"));
        // Feriado móvel: só a BrasilAPI sabe.
        marcar(marcos, cardio, SEXTA_SANTA + "T09:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("Sexta-feira Santa")));
    }

    @Test
    void horariosLivresCombinaFeriadoComAAgenda() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");
        marcar(marcos, cardio, SEGUNDA + "T09:00:00").andExpect(status().isCreated());

        mvc.perform(get("/profissionais/{id}/horarios-livres", cardio).param("data", SEGUNDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clinicaAberta").value(true))
                .andExpect(jsonPath("$.feriadosVerificados").value(true))
                .andExpect(jsonPath("$.fonteFeriados").value("BrasilAPI"))
                .andExpect(jsonPath("$.horarios.length()").value(19))
                .andExpect(jsonPath("$.horarios", not(hasItem("09:00:00"))))
                .andExpect(jsonPath("$.horarios", hasItem("09:30:00")));

        mvc.perform(get("/profissionais/{id}/horarios-livres", cardio).param("data", FERIADO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clinicaAberta").value(false))
                .andExpect(jsonPath("$.feriado").value("Independência do Brasil"))
                .andExpect(jsonPath("$.horarios.length()").value(0));

        mvc.perform(get("/profissionais/999/horarios-livres").param("data", SEGUNDA)).andExpect(status().isNotFound());
        mvc.perform(get("/profissionais/{id}/horarios-livres", cardio).param("data", "06/09/2027"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void brasilApiForaDoArUsaATabelaLocalSemDerrubarAApi() throws Exception {
        when(feriadoClient.buscarPorAno(anyInt())).thenReturn(Optional.empty());
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long marcos = paciente("Marcos Oliveira");

        mvc.perform(get("/profissionais/{id}/horarios-livres", cardio).param("data", FERIADO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feriadosVerificados").value(false))
                .andExpect(jsonPath("$.fonteFeriados", containsString("Tabela local")))
                .andExpect(jsonPath("$.feriado").value("Independência do Brasil"))
                .andExpect(jsonPath("$.clinicaAberta").value(false));

        // Feriado de data fixa continua barrado pela tabela local.
        marcar(marcos, cardio, FERIADO + "T09:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("R5")));
        // Feriado móvel não está na tabela local: a marcação passa (limitação documentada).
        marcar(marcos, cardio, SEXTA_SANTA + "T09:00:00").andExpect(status().isCreated());
    }

    // ------------------------------------------------------------ aplicação: estatísticas

    @Test
    void estatisticasPorStatusEEspecialidade() throws Exception {
        long cardio = profissional("Dra. Helena Martins", "Cardiologia", "CRM-SC 1");
        long nutri = profissional("Carla Nunes", "Nutrição", "CRN-10 3");
        long marcos = paciente("Marcos Oliveira");
        long ana = paciente("Ana Souza");
        long c1 = id(marcar(marcos, cardio, SEGUNDA + "T09:00:00"));
        marcar(ana, cardio, SEGUNDA + "T10:00:00");
        marcar(marcos, nutri, SEGUNDA + "T10:00:00");
        marcar(ana, nutri, SEGUNDA + "T11:00:00");
        mvc.perform(put("/consultas/{id}/cancelar", c1));

        mvc.perform(get("/estatisticas/consultas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.porStatus.AGENDADA").value(3))
                .andExpect(jsonPath("$.porStatus.CANCELADA").value(1))
                .andExpect(jsonPath("$.porEspecialidade.Cardiologia").value(2))
                .andExpect(jsonPath("$.taxaCancelamentoPercentual").value(25.0));
    }

    // ------------------------------------------------------------ ajudantes

    private long profissional(String nome, String especialidade, String registro) throws Exception {
        return id(enviar(post("/profissionais"), profissionalJson(nome, especialidade, registro))
                .andExpect(status().isCreated()));
    }

    private long paciente(String nome) throws Exception {
        String email = nome.toLowerCase().replace(' ', '.') + "@email.com";
        return id(enviar(post("/pacientes"),
                "{\"nome\": \"" + nome + "\", \"email\": \"" + email + "\", \"telefone\": \"48991234567\"}")
                .andExpect(status().isCreated()));
    }

    private ResultActions marcar(long pacienteId, long profissionalId, String dataHora) throws Exception {
        return enviar(post("/consultas"), consultaJson(pacienteId, profissionalId, dataHora));
    }

    private static String profissionalJson(String nome, String especialidade, String registro) {
        return "{\"nome\": \"" + nome + "\", \"especialidade\": \"" + especialidade
                + "\", \"registroProfissional\": \"" + registro + "\"}";
    }

    private static String consultaJson(long pacienteId, long profissionalId, String dataHora) {
        return "{\"pacienteId\": " + pacienteId + ", \"profissionalId\": " + profissionalId
                + ", \"dataHora\": \"" + dataHora + "\"}";
    }

    private ResultActions enviar(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder req,
                                 String corpo) throws Exception {
        return mvc.perform(req.contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private long id(ResultActions resultado) throws Exception {
        JsonNode corpo = json.readTree(resultado.andReturn().getResponse().getContentAsString());
        return corpo.get("id").asLong();
    }
}
