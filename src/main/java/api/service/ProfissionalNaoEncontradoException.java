package api.service;

// CAMADA: Service (exceção)
// RESPONSABILIDADE: 404 de profissional que não existe.
// SITUAÇÃO: implementada.
public class ProfissionalNaoEncontradoException extends RecursoNaoEncontradoException {

    public ProfissionalNaoEncontradoException(Long id) {
        super("Profissional não encontrado: " + id);
    }
}
