package api.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// CAMADA: DTO
// RESPONSABILIDADE: agenda livre de um profissional num dia, com o feriado (dado externo).
// SITUAÇÃO: implementada.
public record HorariosLivresDTO(
        ProfissionalResponseDTO profissional,
        LocalDate data,
        boolean clinicaAberta,
        String feriado,
        boolean feriadosVerificados,
        List<LocalTime> horarios
) {
}
