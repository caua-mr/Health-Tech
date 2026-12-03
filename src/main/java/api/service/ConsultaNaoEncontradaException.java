package api.service;

// CAMADA: Service (exceção)
// RESPONSABILIDADE: 404 de consulta que não existe.
// SITUAÇÃO: implementada.
public class ConsultaNaoEncontradaException extends RecursoNaoEncontradoException {

    public ConsultaNaoEncontradaException(Long id) {
        super("Consulta não encontrada: " + id);
    }
}
