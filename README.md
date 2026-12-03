# Healthtech

Sistema de agendamento para uma clínica de bairro: a recepção marca, remarca e cancela consultas, e o sistema impede conflito de horário, vaga duplicada, consulta fora do expediente e em feriado.

Projeto Final da disciplina de Backend (Engenharia de Software, SATC).

## Integrantes

| Nome | GitHub |
|---|---|
| Mateo Ramiro Zapelini | [@mateoramiro](https://github.com/mateoramiro) |
| Caua Medeiros | [@caua-mr](https://github.com/caua-mr) |
| NOME COMPLETO | [@USUARIO-DO-3º-INTEGRANTE](https://github.com/USUARIO-DO-3º-INTEGRANTE) |

## O problema

**Tema:** Saúde e Bem-Estar. **Aplicação prática:** visualização de dados (estatísticas das consultas).

Numa clínica pequena de bairro, a agenda fica num caderno e em conversas de WhatsApp. Pacientes são marcados no mesmo horário, no fim de semana ou em feriado, uma pessoa ocupa duas vagas da mesma especialidade e quem desmarca em cima da hora deixa a vaga perdida. A clínica também não sabe quantas consultas são canceladas nem quais especialidades têm mais procura.

| # | Regra | Onde está |
|---|---|---|
| R1 | Um profissional não tem duas consultas agendadas no mesmo horário | `ConsultaService` |
| R2 | Um paciente tem só uma consulta agendada por especialidade | `ConsultaService` |
| R3 | Atendimento de segunda a sexta, das 08:00 às 18:00, de 30 em 30 minutos | `Expediente` e `ConsultaService` |
| R4 | Cancelar ou remarcar exige 2 horas de antecedência | `ConsultaService` |
| R5 | Não há atendimento em feriado nacional | `CalendarioService` e `ConsultaService` |

## Tecnologias

Java 25, Spring Boot 3.5 (Web, Validation), Spring Data JPA, PostgreSQL 16, Docker Compose, Flyway, springdoc-openapi (Swagger) e `RestClient` com a [BrasilAPI](https://brasilapi.com.br).

## Limitações

- Só feriados **nacionais**: estaduais e municipais não são considerados.
- Se a BrasilAPI não responder, a marcação é aceita sem a checagem de feriado (R5). A rota de horários livres avisa com `feriadosVerificados: false`.
- Sem autenticação, frontend ou testes automatizados.
- Duas marcações exatamente simultâneas no mesmo horário são barradas pelo índice do banco, mas a segunda recebe `500` em vez de `400`.

## Arquitetura e entidades

Controller → Service → Repository, com DTOs e Mappers. A chamada externa fica no pacote `client`.

| Entidade | Representa | Relacionamento |
|---|---|---|
| `Profissional` | Quem atende, com especialidade e registro | `@OneToMany` com `Consulta` |
| `Paciente` | Quem marca consulta | `@OneToMany` com `Consulta` |
| `Consulta` | Horário marcado e seu status | `@ManyToOne` com as duas |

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

**Carta C1:** horários livres, considerando os feriados. Sucesso: `200`.

Resposta:

```json
{"profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "data": "2027-03-15", "clinicaAberta": true, "feriado": null, "feriadosVerificados": true, "horarios": ["08:00:00", "08:30:00", "09:00:00"]}
```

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

Marca (R1, R2, R3, R5). Sucesso: `201`.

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

Remarca (R1 a R5). Sucesso: `200`.

Requisição:

```json
{"pacienteId": 1, "profissionalId": 1, "dataHora": "2027-03-15T09:30:00"}
```

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "AGENDADA"}
```

#### `PUT /consultas/1/cancelar`

Cancela (R4). Sucesso: `200`.

Resposta:

```json
{"id": 1, "paciente": {"id": 1, "nome": "Marcos Oliveira", "email": "marcos.oliveira@email.com", "telefone": "48991234567"}, "profissional": {"id": 1, "nome": "Dra. Helena Martins", "especialidade": "Cardiologia", "registroProfissional": "CRM-SC 48213"}, "dataHora": "2027-03-15T09:30:00", "status": "CANCELADA"}
```

#### `PUT /consultas/1/concluir`

Registra o atendimento. Sucesso: `200`.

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

`404`, id que não existe:

```json
{"status": 404, "erro": "Not Found", "mensagem": "Profissional não encontrado: 999", "caminho": "/profissionais/999", "timestamp": "2027-03-01T10:00:00", "campos": []}
```

## Como executar

Pré-requisitos: JDK 25, Docker Desktop aberto e Git.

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

## Carta-desafio: C1, Elo Externo

| Critério de aceite | Como foi feito |
|---|---|
| Consumir uma API pública real | `client/FeriadoClient` chama `GET https://brasilapi.com.br/api/feriados/v1/{ano}` com `RestClient` |
| Tratar falha sem derrubar a aplicação | Timeout de 2 s para conectar e 3 s para ler; o erro vira log `WARN` e a API segue sem a checagem |
| Combinar o dado externo com o próprio | `GET /profissionais/{id}/horarios-livres` cruza feriados, expediente e consultas agendadas; R5 barra a marcação |

Para demonstrar a falha: troque `feriados.url` em `application.properties` por `http://localhost:9`, reinicie e chame a rota de horários livres.

## Documentação

[Modelo de domínio](docs/modelo-de-dominio.md), [contrato da API](docs/contrato-da-api.md), [plano da carta](docs/plano-da-carta.md) e [autoavaliação da Etapa 1](docs/autoavaliacao.md).
