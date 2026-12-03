# Healthtech

Sistema de agendamento para uma clínica de bairro: a recepção marca, remarca e cancela consultas, e o sistema impede conflito de horário, vaga duplicada, consulta fora do expediente e em feriado.

Projeto Final (N3) da disciplina de Backend (Engenharia de Software, SATC): a API da Etapa 1 evoluída com a carta-desafio **C1, Elo Externo** (integração com a BrasilAPI).

## Índice

- [Integrantes](#integrantes)
- [O problema](#o-problema)
- [Tecnologias](#tecnologias)
- [Limitações](#limitações)
- [Arquitetura e entidades](#arquitetura-e-entidades)
- [Rotas](#rotas)
- [Erros HTTP](#erros-http)
- [Como executar](#como-executar)
- [Testes automatizados](#testes-automatizados)
- [Carta-desafio: C1, Elo Externo](#carta-desafio-c1-elo-externo)
- [Situação do projeto](#situação-do-projeto)
- [Documentação](#documentação)

## Integrantes

| Nome | GitHub |
|---|---|
| Mateo Ramiro Zapelini | [@mateoramiro](https://github.com/mateoramiro) |
| Caua Medeiros | [@caua-mr](https://github.com/caua-mr) |

## O problema

**Tema:** Saúde e Bem-Estar. **Aplicação prática:** visualização de dados (estatísticas das consultas, em `GET /estatisticas/consultas`).

**Quem usa:** a recepção da clínica, que cadastra profissionais e pacientes e marca, remarca, cancela e conclui as consultas; e a gestão, que acompanha os números.

Numa clínica pequena de bairro, a agenda fica num caderno e em conversas de WhatsApp. Pacientes são marcados no mesmo horário, no fim de semana ou em feriado, uma pessoa ocupa duas vagas da mesma especialidade e quem desmarca em cima da hora deixa a vaga perdida. A clínica também não sabe quantas consultas são canceladas nem quais especialidades têm mais procura.

| # | Regra | Onde está |
|---|---|---|
| R1 | Um profissional não tem duas consultas agendadas no mesmo horário | `ConsultaService` |
| R2 | Um paciente tem só uma consulta agendada por especialidade | `ConsultaService` |
| R3 | Atendimento de segunda a sexta, das 08:00 às 18:00, de 30 em 30 minutos | `Expediente` e `ConsultaService` |
| R4 | Cancelar ou remarcar exige 2 horas de antecedência | `ConsultaService` |
| R5 | Não há atendimento em feriado nacional | `CalendarioService` e `ConsultaService` |

## Tecnologias

| Tecnologia | Para quê |
|---|---|
| Java 25 e Spring Boot 3.5 (Web, Validation) | A API REST e as validações dos DTOs |
| Spring Data JPA (Hibernate) | Entidades, Repositories, paginação (`Pageable`) e filtros (`Specification`) |
| PostgreSQL 16 com Docker Compose | O banco, na porta 5437 |
| Flyway | As migrations `V1` a `V3`, que criam as tabelas |
| springdoc-openapi (Swagger) | A documentação viva em `/swagger-ui.html` |
| `RestClient` + [BrasilAPI](https://brasilapi.com.br/docs#tag/Feriados-Nacionais) | **Carta C1:** consulta os feriados nacionais. Já vem no `spring-boot-starter-web`, sem dependência nova |
| JUnit 5, MockMvc e embedded-postgres | Os testes automatizados (`./mvnw test`), com um PostgreSQL embutido, sem Docker |

## Limitações

- Só feriados **nacionais**: estaduais e municipais não são considerados. A BrasilAPI lista o Carnaval como feriado nacional, e a clínica segue essa lista.
- Se a BrasilAPI não responder, a R5 usa uma tabela local com os feriados de **data fixa** (1/1, 21/4, 1/5, 7/9, 12/10, 2/11, 15/11, 20/11 e 25/12). Os móveis (Carnaval, Sexta-feira Santa, Corpus Christi) só são barrados com a BrasilAPI no ar. A rota de horários livres avisa com `feriadosVerificados: false` e `fonteFeriados`.
- Sem autenticação e sem frontend: as rotas são testadas pelo Swagger UI ou pelo Postman.
- Sem fuso horário: as datas são do horário local do servidor.

## Arquitetura e entidades

Controller → Service → Repository, com DTOs e Mappers. O Controller nunca recebe nem devolve uma `@Entity`: entra um `...RequestDTO` validado com `@Valid` e sai um `...ResponseDTO`. A chamada à API externa fica isolada no pacote `client`.

```
Cliente ──HTTP──> Controller ──DTO──> Service ──> Repository ──> PostgreSQL
                                        │
                                        └──> CalendarioService ──> FeriadoClient ──HTTP──> BrasilAPI
```

| Entidade | Representa | Relacionamento |
|---|---|---|
| `Profissional` | Quem atende, com especialidade e registro no conselho (único) | `@OneToMany` com `Consulta` |
| `Paciente` | Quem marca consulta: nome, e-mail e telefone | `@OneToMany` com `Consulta` |
| `Consulta` | Um horário marcado e o seu status (`AGENDADA`, `CANCELADA` ou `REALIZADA`) | `@ManyToOne` com `Paciente` e com `Profissional` (FKs `fk_consultas_paciente` e `fk_consultas_profissional`) |

Atributos, tipos e o diagrama das tabelas estão em [docs/modelo-de-dominio.md](docs/modelo-de-dominio.md).

**Mapa da estrutura** (todas as classes em `src/main/java/api/`, cada uma com o comentário `CAMADA` / `RESPONSABILIDADE` / `SITUAÇÃO` no topo):

| Entidade | Migration | Model | Repository | DTOs | Mapper | Service | Controller |
|---|---|---|---|---|---|---|---|
| Profissional | `V1__criar_profissionais.sql` | `Profissional` | `ProfissionalRepository` | `ProfissionalRequestDTO`, `ProfissionalResponseDTO` | `ProfissionalMapper` | `ProfissionalService` | `ProfissionalController` |
| Paciente | `V2__criar_pacientes.sql` | `Paciente` | `PacienteRepository` | `PacienteRequestDTO`, `PacienteResponseDTO` | `PacienteMapper` | `PacienteService` | `PacienteController` |
| Consulta | `V3__criar_consultas.sql` | `Consulta`, `StatusConsulta` | `ConsultaRepository` | `ConsultaRequestDTO`, `ConsultaResponseDTO` | `ConsultaMapper` | `ConsultaService` (R1 a R5) | `ConsultaController` |

Todas implementadas. As outras classes do projeto:

| Pacote | Classes |
|---|---|
| `service` | `Expediente` (R3), `CalendarioService` (R5, carta C1), `AgendaService` (horários livres, carta C1), `EstatisticaService` (aplicação prática); exceções `RegraDeNegocioException` (400), `RecursoNaoEncontradoException` (404) e as filhas `ProfissionalNaoEncontradoException`, `PacienteNaoEncontradoException` e `ConsultaNaoEncontradaException` |
| `client` | `FeriadoClient` e `FeriadoDTO`: a chamada à BrasilAPI (carta C1) |
| `controller` | `EstatisticaController` e `ApiExceptionHandler` (todo erro sai como `ErroDTO`) |
| `dto` | `HorariosLivresDTO`, `EstatisticasDTO`, `PaginaDTO`, `StatusFiltro`, `ErroDTO` e `CampoErroDTO` |
| `repository` | `Filtros`: os filtros opcionais das listagens |
| `config` | `OpenApiConfig`: o cabeçalho do Swagger |

## Rotas

As listagens aceitam `page`, `size` e `sort`.

### Profissionais

#### `POST /profissionais`

Cadastra (registro não pode repetir). Sucesso: `201`.

Requisição:

```json
{"nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}
```

Resposta:

```json
{"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}
```

#### `GET /profissionais?nome=hel&especialidade=cardio&page=0&size=20&sort=nome,asc`

Lista com filtros e paginação. Sucesso: `200`.

Resposta:

```json
{"conteudo": [{"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}], "pagina": 0, "tamanho": 20, "totalElementos": 1, "totalPaginas": 1}
```

#### `GET /profissionais/1`

Busca um. Sucesso: `200`.

Resposta:

```json
{"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}
```

#### `PUT /profissionais/1`

Atualiza. Sucesso: `200`.

Requisição:

```json
{"nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}
```

Resposta:

```json
{"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}
```

#### `DELETE /profissionais/1`

Remove quem não tem consultas. Sucesso: `204`.

Sem corpo na resposta.

#### `GET /profissionais/1/horarios-livres?data=2027-03-15`

**Carta C1:** horários livres do profissional no dia. Junta o expediente (R3), as consultas já agendadas (R1) e os feriados da BrasilAPI (R5). Sucesso: `200`. Erros: `400` (data ausente ou fora de `yyyy-MM-dd`) e `404`.

Resposta num dia útil (a lista vem só com os horários que ainda aceitam marcação, aqui encurtada):

```json
{"profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "data": "2027-03-15", "clinicaAberta": true, "feriado": null, "feriadosVerificados": true, "fonteFeriados": "BrasilAPI", "horarios": ["08:00:00", "08:30:00", "09:00:00"]}
```

Resposta num feriado (`GET /profissionais/1/horarios-livres?data=2027-09-07`):

```json
{"profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "data": "2027-09-07", "clinicaAberta": false, "feriado": "Independência do Brasil", "feriadosVerificados": true, "fonteFeriados": "BrasilAPI", "horarios": []}
```

Com a BrasilAPI fora do ar, a rota continua respondendo `200`, com `"feriadosVerificados": false` e `"fonteFeriados": "Tabela local de feriados fixos (BrasilAPI indisponível)"`.

### Pacientes

#### `POST /pacientes`

Cadastra. Sucesso: `201`.

Requisição:

```json
{"nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}
```

Resposta:

```json
{"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}
```

#### `GET /pacientes?nome=marcos&email=email.com&sort=nome`

Lista com filtros e paginação. Sucesso: `200`.

Resposta:

```json
{"conteudo": [{"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}], "pagina": 0, "tamanho": 20, "totalElementos": 1, "totalPaginas": 1}
```

#### `GET /pacientes/1`

Busca um. Sucesso: `200`.

Resposta:

```json
{"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}
```

#### `PUT /pacientes/1`

Atualiza. Sucesso: `200`.

Requisição:

```json
{"nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}
```

Resposta:

```json
{"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}
```

#### `DELETE /pacientes/1`

Remove quem não tem consultas. Sucesso: `204`.

Sem corpo na resposta.

### Consultas

#### `POST /consultas`

Marca (R1, R2, R3, R5). Sucesso: `201`. Erros: `400` (campo inválido ou regra violada) e `404` (paciente ou profissional que não existe).

Requisição:

```json
{"pacienteId": 1, "profissionalId": 1, "dataHora": "2027-03-15T09:30:00"}
```

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "AGENDADA"}
```

#### `GET /consultas?status=AGENDADA&profissionalId=1&pacienteId=1&de=2027-03-01T00:00:00&ate=2027-03-31T23:59:59&sort=dataHora,desc`

Lista com filtros e paginação. Sucesso: `200`.

Resposta:

```json
{"conteudo": [{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "AGENDADA"}], "pagina": 0, "tamanho": 20, "totalElementos": 1, "totalPaginas": 1}
```

#### `GET /consultas/1`

Busca uma. Sucesso: `200`.

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "AGENDADA"}
```

#### `PUT /consultas/1`

Remarca (R1 a R5: o horário novo passa pelas mesmas regras da marcação, e a R4 exige 2 horas de antecedência). Sucesso: `200`.

Requisição:

```json
{"pacienteId": 1, "profissionalId": 1, "dataHora": "2027-03-15T09:30:00"}
```

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "AGENDADA"}
```

#### `PUT /consultas/1/cancelar`

Cancela (R4). O horário volta a ficar livre. Sucesso: `200`.

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "CANCELADA"}
```

#### `PUT /consultas/1/concluir`

Registra o atendimento. Só uma consulta `AGENDADA` pode ser concluída. Sucesso: `200`.

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "REALIZADA"}
```

#### `DELETE /consultas/1`

Remove uma consulta cancelada. Sucesso: `204`.

Sem corpo na resposta.

### Estatísticas

#### `GET /estatisticas/consultas?de=2027-03-01T00:00:00&ate=2027-03-31T23:59:59`

Totais por status e especialidade. Sucesso: `200`.

Resposta:

```json
{"total": 4, "porStatus": {"AGENDADA": 3, "CANCELADA": 1}, "porEspecialidade": {"Cardiologia": 3, "Nutrição": 1}, "taxaCancelamentoPercentual": 25.0}
```

## Erros HTTP

`400`, campo inválido:

```json
{"status": 400, "erro": "Bad Request", "mensagem": "Dados inválidos: confira a lista de campos", "caminho": "/pacientes", "timestamp": "2027-03-01T10:00:00", "campos": [{"campo": "email", "mensagem": "E-mail inválido"}]}
```

`400`, regra de negócio:

```json
{"status": 400, "erro": "Bad Request", "mensagem": "R5: a clínica não atende em feriado nacional (Independência do Brasil)", "caminho": "/consultas", "timestamp": "2027-03-01T10:00:00", "campos": []}
```

`400`, parâmetro de URL inválido:

```json
{"status": 400, "erro": "Bad Request", "mensagem": "Parâmetro inválido ou ausente na URL", "caminho": "/consultas", "timestamp": "2027-03-01T10:00:00", "campos": []}
```

`400`, regra de negócio barrada no cancelamento:

```json
{"status": 400, "erro": "Bad Request", "mensagem": "R4: a consulta só pode ser cancelada ou remarcada com pelo menos 2 horas de antecedência", "caminho": "/consultas/1/cancelar", "timestamp": "2027-03-01T10:00:00", "campos": []}
```

`404`, id que não existe:

```json
{"status": 404, "erro": "Not Found", "mensagem": "Profissional não encontrado: 999", "caminho": "/profissionais/999", "timestamp": "2027-03-01T10:00:00", "campos": []}
```

## Como executar

Pré-requisitos: JDK 25, Docker Desktop aberto e Git. As variáveis do banco (URL, usuário e senha, só valores locais) já estão em `src/main/resources/application.properties` e no `docker-compose.yml`: não precisa configurar nada.

```bash
git clone https://github.com/Mateoramiro/Health-Tech.git
cd Health-Tech

docker compose up -d          # sobe o PostgreSQL na porta 5437
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

Com a API no ar:

| Endereço | O que é |
|---|---|
| <http://localhost:8080/swagger-ui.html> | Swagger UI: as rotas, com **Try it out** para enviar requisições |
| <http://localhost:8080/v3/api-docs> | O contrato OpenAPI em JSON |

Para testar as rotas, use o Swagger UI ou o **Postman**. No Postman, importe todas as rotas de uma vez: **Import** → **Link** → `http://localhost:8080/v3/api-docs`.

Para ver as regras funcionando, siga esta ordem (use uma data futura, de segunda a sexta, nas consultas):

1. Cadastre dois profissionais da mesma especialidade (`POST /profissionais`, por exemplo dois cardiologistas) e um de outra (uma nutricionista).
2. Cadastre dois pacientes (`POST /pacientes`).
3. Marque uma consulta do primeiro paciente com o primeiro cardiologista (`POST /consultas`).
4. Tente marcar o segundo paciente com o mesmo cardiologista no mesmo horário: a **R1** barra.
5. Tente marcar o primeiro paciente com o segundo cardiologista: a **R2** barra, porque ele já tem cardiologia. Com a nutricionista, passa.
6. Tente uma data de sábado, ou um horário como `09:15`: a **R3** barra. Em um feriado nacional (como `2027-09-07`), a **R5** barra.
7. Cancele a primeira consulta (`PUT /consultas/{id}/cancelar`) e repita o passo 5: agora passa. A **R4** barra o cancelamento de uma consulta que começa em menos de 2 horas.
8. Carta C1: chame `GET /profissionais/1/horarios-livres?data=2027-09-06` (dia útil, sem o horário já marcado) e `?data=2027-09-07` (feriado, clínica fechada).
9. Veja os números em `GET /estatisticas/consultas`.

Para parar: `Ctrl+C` na API e `docker compose stop` no banco. Para apagar o banco e rodar as migrations do zero: `docker compose down -v` e suba de novo.

### Executar pelo PostgreSQL (sem Docker)

Use esta opção se o Docker não roda na sua máquina. Pré-requisitos: JDK 25, Git e PostgreSQL instalado (porta `5432`).

**1.** Crie o usuário e o banco (no DBeaver ou no `psql`, conectado como `postgres`):

```sql
CREATE USER healthtech WITH PASSWORD 'healthtech';
CREATE DATABASE healthtech OWNER healthtech;
```

**2.** Na pasta do projeto, suba a API apontando para a porta `5432`, sem editar nenhum arquivo:

```powershell
# Windows (PowerShell)
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/healthtech"
.\mvnw.cmd spring-boot:run
```

```bash
# Linux ou Mac
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/healthtech ./mvnw spring-boot:run
```

## Testes automatizados

```bash
./mvnw test        # Windows: .\mvnw.cmd test
```

Não precisa de Docker: os testes sobem um PostgreSQL embutido, rodam as migrations nele e chamam as rotas pelo `MockMvc`, passando por todas as camadas. São 15 testes:

| Arquivo | O que prova |
|---|---|
| `src/test/java/api/ApiIntegracaoTest.java` | API simples (`POST`, `GET`, `GET /{id}`, `400` com a lista de campos, `404`), R1 a R5 barrando com `400`, remarcação, conclusão, remoção, horários livres, o fallback com a BrasilAPI fora do ar e as estatísticas |
| `src/test/java/api/client/FeriadoClientTest.java` | O `FeriadoClient` com o serviço inalcançável devolve vazio, sem lançar exceção |

## Carta-desafio: C1, Elo Externo

**Sorteada:** C1, Elo Externo (Aula 12, Integração de Serviços). **Serviço externo:** [BrasilAPI, feriados nacionais](https://brasilapi.com.br/docs#tag/Feriados-Nacionais), `GET https://brasilapi.com.br/api/feriados/v1/{ano}`. O plano está em [docs/plano-da-carta.md](docs/plano-da-carta.md).

**Por que faz sentido no tema:** a clínica não atende em feriado. Antes, a recepção precisava lembrar de cada feriado (inclusive os móveis, como Carnaval e Corpus Christi) e pacientes eram marcados em dia de clínica fechada. Com a BrasilAPI, a API sabe sozinha quais dias são feriado, sem a clínica manter uma tabela que muda todo ano. Isso virou a regra **R5**.

| Critério de aceite | Como foi feito | Onde está |
|---|---|---|
| Consumir uma API pública real via `RestClient` | `FeriadoClient` chama a BrasilAPI com o `RestClient` montado a partir do `RestClient.Builder` do Spring Boot. O endereço fica em `feriados.url`. Os feriados de cada ano ficam em cache: a BrasilAPI é chamada uma vez por ano consultado | `client/FeriadoClient.java`, `client/FeriadoDTO.java` |
| Tratar falha sem derrubar a aplicação | Timeout de 2 s para conectar e 3 s para ler (`spring.http.client.*`). Qualquer falha (timeout, erro HTTP, fora do ar) vira log `WARN` e `Optional` vazio. O `CalendarioService` então cai para a tabela local dos feriados de data fixa (**fallback**), e a resposta avisa em `feriadosVerificados` e `fonteFeriados` | `client/FeriadoClient.java`, `service/CalendarioService.java`, teste `brasilApiForaDoArUsaATabelaLocalSemDerrubarAApi` |
| Combinar o dado externo com o próprio | `GET /profissionais/{id}/horarios-livres` cruza o feriado (externo) com o expediente e as consultas agendadas do profissional (próprios). E `POST /consultas` e `PUT /consultas/{id}` usam o feriado na regra R5 | `service/AgendaService.java`, `service/ConsultaService.java` (`validarMarcacao`) |

**Para demonstrar a falha:** troque `feriados.url` em `application.properties` por `http://localhost:9`, reinicie e chame `GET /profissionais/1/horarios-livres?data=2027-09-07`. A resposta continua `200`, com `"feriadosVerificados": false`, e o console mostra o `WARN`. Marcar em `2027-09-07` continua barrado (data fixa); em `2027-03-26` (Sexta-feira Santa, móvel), passa.

## Situação do projeto

Tudo o que está neste README está implementado e testado: as 3 entidades com todas as camadas, as 19 rotas, as regras R1 a R5, a carta C1 e as estatísticas. Os testes automatizados (`./mvnw test`) passam, e a rota de horários livres foi conferida contra a BrasilAPI real.

## Documentação

| Documento | O que tem |
|---|---|
| [docs/modelo-de-dominio.md](docs/modelo-de-dominio.md) | Entidades, atributos, relacionamentos, diagrama ER e onde cada regra atua |
| [docs/contrato-da-api.md](docs/contrato-da-api.md) | Todas as rotas, DTOs, exemplos e mensagens de erro |
| [docs/plano-da-carta.md](docs/plano-da-carta.md) | Entrega 01 do N3: o plano da carta C1 |
| [docs/autoavaliacao.md](docs/autoavaliacao.md) | A autoavaliação do grupo, critério por critério |
