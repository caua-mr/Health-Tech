package api.dto;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

// CAMADA: DTO
// RESPONSABILIDADE: JSON de entrada para marcar consulta: entram só os ids.
// SITUAÇÃO: implementada.
public record ConsultaRequestDTO(

        @Schema(example = "1")
        @NotNull(message = "Paciente é obrigatório")
        Long pacienteId,

        @Schema(example = "1")
        @NotNull(message = "Profissional é obrigatório")
        Long profissionalId,

        @Schema(example = "2027-03-15T09:30:00")
        @NotNull(message = "Data e hora são obrigatórias")
        @Future(message = "Data e hora devem estar no futuro")
        LocalDateTime dataHora

) {
}
