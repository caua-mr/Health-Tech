package api.client;

import java.time.LocalDate;

// CAMADA: Client
// RESPONSABILIDADE: um feriado como a BrasilAPI devolve.
// SITUAÇÃO: implementada.
public record FeriadoDTO(LocalDate date, String name) {
}
