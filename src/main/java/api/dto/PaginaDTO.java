package api.dto;

import java.util.List;
import org.springframework.data.domain.Page;

// CAMADA: DTO
// RESPONSABILIDADE: formato das listagens paginadas.
// SITUAÇÃO: implementada.
public record PaginaDTO<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {

    public static <T> PaginaDTO<T> de(Page<T> page) {
        return new PaginaDTO<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
