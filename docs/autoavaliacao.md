# Autoavaliação

Os 10 critérios que serão avaliados na revisão do código, descritos em `Aula 10-11/AVALIACAO.md`, no repositório da disciplina. Para cada um, a marca do grupo e onde está a evidência.

- ✅ atende
- ◐ atende em parte (diga o que falta)
- ❌ não atende

| Critério | Marca | Evidência |
|---|---|---|
| P1 A API sobe seguindo o README | ◐ | `README.md`, seção "Como executar". Falta o grupo confirmar num clone limpo |
| P2 Cada classe no pacote da sua camada | ✅ | `src/main/java/api/` |
| P3 Migrations e `@Entity` de todas as tabelas, e a API sobe | ◐ | `V1` a `V3` em `db/migration/`; `Profissional`, `Paciente` e `Consulta` em `model/`. Falta confirmar a subida |
| P4 DTOs de entrada e de saída de todas as entidades | ✅ | 6 DTOs `...RequestDTO` e `...ResponseDTO` em `dto/` |
| P5 Repository, Mapper, Service e Controller de todas, com o comentário no topo, e o mapa da estrutura | ✅ | Pastas `repository/`, `mapper/`, `service/` e `controller/`; `README.md`, seção "Arquitetura" |
| P6 API simples: `POST`, `GET` e `GET /{id}`, com `400` e `404` | ◐ | `ProfissionalController`. Falta testar com a API no ar |
| P7 No mínimo 3 regras de negócio implementadas, com `400` quando violadas | ◐ | R1 a R3 em `ConsultaService.agendar`, R4 em `ConsultaService.cancelar`. Falta testar pela API |
| P8 As regras atendem ao problema e ao tema | ✅ | `README.md`, seção "O problema" |
| P9 Código igual ao desenho | ✅ | `docs/modelo-de-dominio.md` e `docs/contrato-da-api.md` |
| P10 README completo e bem escrito | ◐ | `README.md`. Falta o nome do 3º integrante |

**Pontos que o grupo espera no projeto:** 3,75 (passa a 5,0 quando os itens ◐ forem confirmados)

A apresentação vale os outros 5,0 pontos: são 3 perguntas, feitas na Aula 11.
