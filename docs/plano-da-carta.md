# Plano da carta (Entrega 01)

**Carta sorteada:** C1, Elo Externo.

**Serviço externo:** BrasilAPI, feriados nacionais (`/api/feriados/v1/{ano}`).

**Entidades e rotas afetadas:** `Consulta` e `Profissional`. `POST /consultas` e `PUT /consultas/{id}` passam a recusar feriado (R5); rota nova `GET /profissionais/{id}/horarios-livres`.

**Dependências novas no `pom.xml`:** nenhuma. O `RestClient` já vem no `spring-boot-starter-web`.

**Maior risco:** o serviço externo ficar fora do ar ou lento. Tratamento: timeout curto, cache por ano e marcação liberada quando não for possível consultar.
