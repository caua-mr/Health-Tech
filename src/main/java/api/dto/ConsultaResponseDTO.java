package api.dto;

import java.time.LocalDateTime;

// CAMADA: DTO
// RESPONSABILIDADE: JSON de saída de consulta, com paciente e profissional completos.
// SITUAÇÃO: implementada.
public record ConsultaResponseDTO(

        Long id,

        PacienteResponseDTO paciente,

        ProfissionalResponseDTO profissional,

        LocalDateTime dataHora,

        String status

) {
}
