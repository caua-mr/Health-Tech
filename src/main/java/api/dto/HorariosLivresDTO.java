package api.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

// CAMADA: DTO
// RESPONSABILIDADE: agenda livre de um profissional num dia, com o feriado (dado externo).
// SITUAÇÃO: implementada.
@Schema(description = "Agenda livre de um profissional num dia: dado próprio (consultas) + dado externo (feriados)")
public record HorariosLivresDTO(

        @Schema(description = "O profissional (dado próprio)")
        ProfissionalResponseDTO profissional,

        @Schema(description = "O dia consultado", example = "2027-09-06")
        LocalDate data,

        @Schema(description = "false em sábado, domingo ou feriado", example = "true")
        boolean clinicaAberta,

        @Schema(description = "Nome do feriado nacional, ou null", example = "Independência do Brasil")
        String feriado,

        @Schema(description = "true quando a BrasilAPI respondeu; false quando foi usada a tabela local", example = "true")
        boolean feriadosVerificados,

        @Schema(description = "De onde veio a informação de feriado", example = "BrasilAPI")
        String fonteFeriados,

        @Schema(description = "Horários que ainda aceitam marcação (futuros, no expediente e sem consulta agendada)")
        List<LocalTime> horarios
) {
}
