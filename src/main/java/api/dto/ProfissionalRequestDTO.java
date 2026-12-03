package api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// CAMADA: DTO
// RESPONSABILIDADE: JSON de entrada de profissional, com as validações.
// SITUAÇÃO: implementada.
public record ProfissionalRequestDTO(

        @Schema(example = "Dra. Helena Martins")
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres")
        String nome,

        @Schema(example = "Cardiologia")
        @NotBlank(message = "Especialidade é obrigatória")
        @Size(max = 100, message = "Especialidade deve ter no máximo 100 caracteres")
        String especialidade,

        @Schema(example = "CRM-SC 48213")
        @NotBlank(message = "Registro profissional é obrigatório")
        @Size(max = 30, message = "Registro profissional deve ter no máximo 30 caracteres")
        String registroProfissional

) {
}
