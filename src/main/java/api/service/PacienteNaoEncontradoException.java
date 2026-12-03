package api.service;

// CAMADA: Service (exceção)
// RESPONSABILIDADE: 404 de paciente que não existe.
// SITUAÇÃO: implementada.
public class PacienteNaoEncontradoException extends RecursoNaoEncontradoException {

    public PacienteNaoEncontradoException(Long id) {
        super("Paciente não encontrado: " + id);
    }
}
