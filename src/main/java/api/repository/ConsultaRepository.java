package api.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import api.model.Consulta;
import api.model.StatusConsulta;

// CAMADA: Repository
// RESPONSABILIDADE: ler e gravar consultas.
// SITUAÇÃO: implementada.
public interface ConsultaRepository extends JpaRepository<Consulta, Long>, JpaSpecificationExecutor<Consulta> {

    // R1: o profissional já tem consulta nesse horário com esse status?
    boolean existsByProfissionalIdAndDataHoraAndStatus(Long profissionalId, LocalDateTime dataHora,
                                                       StatusConsulta status);

    // R2: o paciente já tem consulta nessa especialidade com esse status?
    boolean existsByPacienteIdAndProfissionalEspecialidadeIgnoreCaseAndStatus(Long pacienteId,
            String especialidade, StatusConsulta status);

    // As duas abaixo são as mesmas regras, ignorando a consulta que está sendo remarcada.
    boolean existsByProfissionalIdAndDataHoraAndStatusAndIdNot(Long profissionalId, LocalDateTime dataHora,
                                                               StatusConsulta status, Long id);

    boolean existsByPacienteIdAndProfissionalEspecialidadeIgnoreCaseAndStatusAndIdNot(Long pacienteId,
            String especialidade, StatusConsulta status, Long id);

    boolean existsByProfissionalId(Long profissionalId);

    boolean existsByPacienteId(Long pacienteId);
}
