package api.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestParam;
import api.dto.PaginaDTO;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import api.dto.HorariosLivresDTO;
import api.service.AgendaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import api.dto.ErroDTO;
import api.dto.ProfissionalRequestDTO;
import api.dto.ProfissionalResponseDTO;
import api.service.ProfissionalService;

// CAMADA: Controller
// RESPONSABILIDADE: rotas de /profissionais: recebe o DTO, chama o ProfissionalService
//                   (e o AgendaService, na rota da carta C1) e devolve o DTO de saída.
// ROTAS ATENDIDAS: POST /profissionais, GET /profissionais, GET /profissionais/{id},
//                  PUT /profissionais/{id}, DELETE /profissionais/{id} e
//                  GET /profissionais/{id}/horarios-livres (carta C1).
// SITUAÇÃO: implementada.
@Tag(name = "Profissionais", description = "Cadastro e consulta dos profissionais que atendem na clínica")
@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {

    private final ProfissionalService service;

    private final AgendaService agendaService;

    public ProfissionalController(ProfissionalService service, AgendaService agendaService) {
        this.service = service;
        this.agendaService = agendaService;
    }

    @Operation(summary = "Cadastra um profissional", description = "O id é definido pela API. "
            + "Dois profissionais não podem ter o mesmo registro profissional.")
    @ApiResponse(responseCode = "201", description = "Profissional cadastrado: o corpo já traz o id gerado")
    @ApiResponse(responseCode = "400", description = "Corpo inválido (a lista \"campos\" diz o que corrigir) "
            + "ou registro profissional já cadastrado",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @PostMapping
    public ResponseEntity<ProfissionalResponseDTO> criar(@Valid @RequestBody ProfissionalRequestDTO dto) {
        ProfissionalResponseDTO criado = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @Operation(summary = "Lista os profissionais", description = "Sem profissionais cadastrados, a lista vem vazia, não 404.")
    @ApiResponse(responseCode = "200", description = "Lista de profissionais (pode vir vazia)")
    @GetMapping
    public PaginaDTO<ProfissionalResponseDTO> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String especialidade,
            @ParameterObject @PageableDefault(sort = "nome") Pageable pageable) {
        return service.listar(nome, especialidade, pageable);
    }

    @Operation(summary = "Busca um profissional pelo id")
    @ApiResponse(responseCode = "200", description = "Profissional encontrado")
    @ApiResponse(responseCode = "404", description = "Não existe profissional com esse id",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @GetMapping("/{id}")
    public ProfissionalResponseDTO buscarPorId(
            @Parameter(description = "Id do profissional", example = "1") @PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Atualiza um profissional", description = "Substitui nome, especialidade e registro. "
            + "O registro não pode ser o de outro profissional.")
    @ApiResponse(responseCode = "200", description = "Profissional atualizado")
    @ApiResponse(responseCode = "400", description = "Corpo inválido (a lista \"campos\" diz o que corrigir) "
            + "ou registro profissional de outro cadastro",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @ApiResponse(responseCode = "404", description = "Não existe profissional com esse id",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @PutMapping("/{id}")
    public ProfissionalResponseDTO atualizar(
            @Parameter(description = "Id do profissional", example = "1") @PathVariable Long id,
            @Valid @RequestBody ProfissionalRequestDTO dto) {
        return service.atualizar(id, dto);
    }

    @Operation(summary = "Remove um profissional", description = "Não é possível remover quem já tem consultas registradas.")
    @ApiResponse(responseCode = "204", description = "Profissional removido")
    @ApiResponse(responseCode = "400", description = "O profissional tem consultas registradas",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @ApiResponse(responseCode = "404", description = "Não existe profissional com esse id",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(
            @Parameter(description = "Id do profissional", example = "1") @PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Horários livres do profissional num dia (carta C1)",
            description = "Combina três coisas: o expediente da clínica (R3), as consultas já agendadas do profissional (R1) "
                    + "e os feriados nacionais, que vêm da BrasilAPI (R5). Se a BrasilAPI não responder, a rota continua "
                    + "funcionando com a tabela local dos feriados de data fixa e avisa em \"fonteFeriados\".")
    @ApiResponse(responseCode = "200", description = "Agenda do dia: lista vazia quando a clínica está fechada")
    @ApiResponse(responseCode = "400", description = "Data ausente ou fora do formato yyyy-MM-dd",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @ApiResponse(responseCode = "404", description = "Não existe profissional com esse id",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @GetMapping("/{id}/horarios-livres")
    public HorariosLivresDTO horariosLivres(
            @Parameter(description = "Id do profissional", example = "1") @PathVariable Long id,
            @Parameter(description = "Dia da agenda", example = "2027-09-06")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return agendaService.horariosLivres(id, data);
    }
}
