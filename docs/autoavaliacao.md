# Autoavaliação

Marcas usadas:

- ✅ atende
- ◐ atende em parte (diga o que falta)
- ❌ não atende

## Etapa 1: os 10 critérios da revisão do código

Os critérios de `Aula 10-11/AVALIACAO.md`, no repositório da disciplina, com a marca do grupo e onde está a evidência.

| Critério | Marca | Evidência |
|---|---|---|
| P1 A API sobe seguindo o README | ✅ | `README.md`, seção "Como executar": `docker compose up -d` e `./mvnw spring-boot:run`. As migrations e as entidades sobem juntas também nos testes (`./mvnw test`), que rodam a API inteira contra um PostgreSQL embutido |
| P2 Cada classe no pacote da sua camada | ✅ | `src/main/java/api/`: `controller`, `service`, `mapper`, `repository`, `model`, `dto`, `config` e `client` (carta C1). Nomes na convenção: `PacienteController`, `PacienteService`, `PacienteMapper`, `PacienteRepository`, `Paciente`, `PacienteRequestDTO`, `PacienteResponseDTO` |
| P3 Migrations e `@Entity` de todas as tabelas, com as FKs | ✅ | `V1__criar_profissionais.sql`, `V2__criar_pacientes.sql` e `V3__criar_consultas.sql` (FKs `fk_consultas_paciente` e `fk_consultas_profissional`). `Profissional`, `Paciente` e `Consulta` em `model/`, com `@ManyToOne` e `@OneToMany`. `spring.jpa.hibernate.ddl-auto=validate`: se a entidade não bater com a migration, a API não sobe |
| P4 DTOs de entrada e de saída de todas as entidades | ✅ | 6 DTOs em `dto/`: `ProfissionalRequestDTO`/`ResponseDTO`, `PacienteRequestDTO`/`ResponseDTO`, `ConsultaRequestDTO`/`ResponseDTO`. Os de entrada têm `@NotBlank`, `@Size`, `@Email`, `@Pattern`, `@NotNull` e `@Future`. Nenhum Controller importa `model` |
| P5 Repository, Mapper, Service e Controller de todas, com o comentário no topo, e o mapa da estrutura | ✅ | Todas as classes ligadas pelo construtor e com o cabeçalho `CAMADA` / `RESPONSABILIDADE` / `SITUAÇÃO` (e `REGRAS` / `ROTAS ATENDIDAS` nos Services e Controllers). Mapa na seção "Arquitetura e entidades" do README |
| P6 API simples: `POST`, `GET` e `GET /{id}`, com `400` e `404` | ✅ | As três entidades. `ProfissionalNaoEncontradoException`, `PacienteNaoEncontradoException` e `ConsultaNaoEncontradaException` viram `404` no `ApiExceptionHandler`. Testes `profissionalPostGetEGetPorId`, `campoInvalidoDa400ComALista` e `idQueNaoExisteDa404` |
| P7 No mínimo 3 regras implementadas, com `400` quando violadas | ✅ | 5 regras em `ConsultaService`: R1, R2, R3 e R5 em `validarMarcacao`, R4 em `exigirAntecedencia`. Cada uma tem um teste que faz a API barrar o pedido com `400` e a mensagem da regra (`r1...` a `r5...` em `ApiIntegracaoTest`) |
| P8 As regras atendem ao problema e ao tema | ✅ | `README.md`, seção "O problema": conflito de horário (R1), vaga duplicada na mesma especialidade (R2), expediente da clínica (R3), desmarcação em cima da hora (R4) e feriado (R5) |
| P9 Código igual ao desenho | ✅ | Colunas e rotas iguais às de `docs/modelo-de-dominio.md` e `docs/contrato-da-api.md` |
| P10 README completo e bem escrito | ✅ | Todas as seções do template e do checklist do N3, sem sobra do template, com o que funciona e as limitações |

## Projeto Final (N3)

### Requisitos obrigatórios

| Requisito | Marca | Evidência |
|---|---|---|
| Camadas Controller → Service → Repository | ✅ | `src/main/java/api/`. Nenhuma regra no Controller |
| 3 entidades JPA, duas relacionadas | ✅ | `Profissional`, `Paciente` e `Consulta`; `@OneToMany` / `@ManyToOne` |
| Service com CRUD por entidade | ✅ | `criar`/`agendar`, `listar`, `buscarPorId`, `atualizar` e `remover` nos três Services |
| DTOs de entrada e saída | ✅ | `dto/`. Nenhuma rota expõe `@Entity` |
| Bean Validation + `@RestControllerAdvice` | ✅ | `@Valid` nos Controllers; `ApiExceptionHandler` |
| Paginação e ordenação | ✅ | `Pageable` nas três listagens, resposta em `PaginaDTO` |
| Filtros opcionais | ✅ | `repository/Filtros.java`: nome/especialidade, nome/e-mail, status/paciente/profissional/período |
| PostgreSQL pelo `docker-compose.yml` | ✅ | `docker-compose.yml`, porta 5437 |
| Swagger/OpenAPI | ✅ | `/swagger-ui.html` e `/v3/api-docs` |
| Variáveis do banco commitadas | ✅ | `src/main/resources/application.properties` (valores locais de desenvolvimento) |
| Aplicação prática | ✅ | Visualização de dados: `GET /estatisticas/consultas` |

### Carta C1, Elo Externo

| Critério de aceite | Marca | Evidência |
|---|---|---|
| Consumir uma API pública real via `RestClient` | ✅ | `client/FeriadoClient.java` chama a BrasilAPI (`/api/feriados/v1/{ano}`) |
| Falha tratada sem derrubar a aplicação | ✅ | Timeout (`spring.http.client.*`), log `WARN`, fallback para a tabela local em `CalendarioService`. Testes `brasilApiForaDoArUsaATabelaLocalSemDerrubarAApi` e `FeriadoClientTest` |
| Dado externo combinado com dado próprio | ✅ | `GET /profissionais/{id}/horarios-livres` (feriados + expediente + consultas agendadas) e a regra R5 na marcação. Teste `horariosLivresCombinaFeriadoComAAgenda` |
| Integração faz sentido no tema | ✅ | A clínica não atende em feriado; antes a recepção marcava pacientes em dia de clínica fechada |

### Checklist do README (seção 6 do enunciado)

| Item | Marca |
|---|---|
| Descrição do projeto e integrantes | ✅ |
| Problema: tema e aplicação prática | ✅ |
| Tecnologias, incluindo o que a carta trouxe | ✅ |
| Limitações | ✅ |
| Descrição de cada entidade | ✅ |
| Cada rota com exemplo de requisição e resposta | ✅ |
| Exemplos de erros HTTP | ✅ |
| Como executar localmente (`docker compose up`) | ✅ |
| Carta sorteada e como foi implementada | ✅ |

### Extra

Além da carta, o projeto tem uma suíte de 15 testes automatizados (JUnit 5 + MockMvc + PostgreSQL embutido) que roda com `./mvnw test`, sem Docker.
