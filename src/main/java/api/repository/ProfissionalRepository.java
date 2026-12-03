package api.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import api.model.Profissional;

// CAMADA: Repository
// RESPONSABILIDADE: ler e gravar profissionais.
// SITUAÇÃO: implementada.
public interface ProfissionalRepository extends JpaRepository<Profissional, Long>, JpaSpecificationExecutor<Profissional> {

    boolean existsByRegistroProfissional(String registroProfissional);

    // Para o PUT: o registro é de OUTRO profissional?
    boolean existsByRegistroProfissionalAndIdNot(String registroProfissional, Long id);
}
