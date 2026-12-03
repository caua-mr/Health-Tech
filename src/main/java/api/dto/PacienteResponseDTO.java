package api.dto;

// CAMADA: DTO
// RESPONSABILIDADE: JSON de saída de paciente.
// SITUAÇÃO: implementada.
public record PacienteResponseDTO(

        Long id,

        String nome,

        String email,

        String telefone

) {
}
