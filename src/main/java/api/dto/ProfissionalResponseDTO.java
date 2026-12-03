package api.dto;

// CAMADA: DTO
// RESPONSABILIDADE: JSON de saída de profissional.
// SITUAÇÃO: implementada.
public record ProfissionalResponseDTO(

        Long id,

        String nome,

        String especialidade,

        String registroProfissional

) {
}
