package api.dto;

import java.util.Map;

// CAMADA: DTO
// RESPONSABILIDADE: números das consultas, para alimentar um painel.
// SITUAÇÃO: implementada.
public record EstatisticasDTO(long total, Map<String, Long> porStatus, Map<String, Long> porEspecialidade,
                              double taxaCancelamentoPercentual) {
}
