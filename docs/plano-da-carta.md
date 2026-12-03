# Plano da carta (Entrega 01)

**Carta sorteada:** C1, Elo Externo.

**Serviço externo:** BrasilAPI, feriados nacionais (`/api/feriados/v1/{ano}`).

**Entidades e rotas afetadas:** `Consulta` e `Profissional`. `POST /consultas` e `PUT /consultas/{id}` passam a recusar feriado (R5); rota nova `GET /profissionais/{id}/horarios-livres`.

**Dependências novas no `pom.xml`:** nenhuma. O `RestClient` já vem no `spring-boot-starter-web`.

**Por que essa API:** a clínica não atende em feriado, e os feriados móveis (Carnaval, Sexta-feira Santa, Corpus Christi) mudam todo ano. Em vez de a clínica manter uma tabela, a API pergunta para a BrasilAPI.

**Maior risco:** o serviço externo ficar fora do ar ou lento. Tratamento: timeout curto (2 s para conectar, 3 s para ler), cache por ano e, se a chamada falhar, fallback para uma tabela local com os feriados de data fixa. A resposta avisa de onde veio a informação (`feriadosVerificados` e `fonteFeriados`).

**Como foi feito:** ver a seção "Carta-desafio" do README.
