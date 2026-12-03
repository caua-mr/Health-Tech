package api.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import api.model.Paciente;

// CAMADA: Repository
// RESPONSABILIDADE: ler e gravar pacientes.
// SITUAÇÃO: implementada.
public interface PacienteRepository extends JpaRepository<Paciente, Long>, JpaSpecificationExecutor<Paciente> {
}
