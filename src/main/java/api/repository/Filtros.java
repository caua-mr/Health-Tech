package api.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import api.model.Consulta;
import api.model.Paciente;
import api.model.Profissional;
import api.model.StatusConsulta;

// CAMADA: Repository
// RESPONSABILIDADE: filtros opcionais das listagens. Parâmetro vazio é ignorado.
// SITUAÇÃO: implementada.
public final class Filtros {

    private Filtros() {
    }

    public static Specification<Profissional> profissionais(String nome, String especialidade) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            contem(p, cb, root.get("nome"), nome);
            contem(p, cb, root.get("especialidade"), especialidade);
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    public static Specification<Paciente> pacientes(String nome, String email) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            contem(p, cb, root.get("nome"), nome);
            contem(p, cb, root.get("email"), email);
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    public static Specification<Consulta> consultas(StatusConsulta status, Long pacienteId, Long profissionalId,
                                                    LocalDateTime de, LocalDateTime ate) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (status != null) {
                p.add(cb.equal(root.get("status"), status));
            }
            if (pacienteId != null) {
                p.add(cb.equal(root.get("paciente").get("id"), pacienteId));
            }
            if (profissionalId != null) {
                p.add(cb.equal(root.get("profissional").get("id"), profissionalId));
            }
            if (de != null) {
                p.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("dataHora"), de));
            }
            if (ate != null) {
                p.add(cb.lessThanOrEqualTo(root.<LocalDateTime>get("dataHora"), ate));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    private static void contem(List<Predicate> p, CriteriaBuilder cb, Path<String> campo, String valor) {
        if (valor != null && !valor.isBlank()) {
            p.add(cb.like(cb.lower(campo), "%" + valor.toLowerCase(Locale.ROOT) + "%"));
        }
    }
}
