package api.controller;

import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import api.dto.ErroDTO;
import api.dto.EstatisticasDTO;
import api.service.EstatisticaService;

// CAMADA: Controller
// RESPONSABILIDADE: rotas de /estatisticas (aplicação prática: visualização de dados).
// ROTAS ATENDIDAS: GET /estatisticas/consultas.
// SITUAÇÃO: implementada.
@Tag(name = "Estatísticas", description = "Números das consultas")
@RestController
@RequestMapping("/estatisticas")
public class EstatisticaController {

    private final EstatisticaService service;

    public EstatisticaController(EstatisticaService service) {
        this.service = service;
    }

    @Operation(summary = "Números das consultas", description = "Total, por status, por especialidade e a taxa de "
            + "cancelamento, para alimentar um painel. O período (de/ate) é opcional.")
    @ApiResponse(responseCode = "200", description = "Estatísticas do período")
    @ApiResponse(responseCode = "400", description = "Data fora do formato yyyy-MM-ddTHH:mm:ss",
            content = @Content(schema = @Schema(implementation = ErroDTO.class)))
    @GetMapping("/consultas")
    public EstatisticasDTO consultas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate) {
        return service.consultas(de, ate);
    }
}
