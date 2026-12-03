package api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Table;

// CAMADA: Model
// RESPONSABILIDADE: quem atende na clínica (tabela profissionais, migration V1).
// SITUAÇÃO: implementada.
@Entity
@Table(name = "profissionais")
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, length = 100)
    private String especialidade;

    @Column(name = "registro_profissional", nullable = false, unique = true, length = 30)
    private String registroProfissional;

    // Lado "um" do relacionamento: a chave estrangeira fica em consultas.
    @OneToMany(mappedBy = "profissional")
    private List<Consulta> consultas = new ArrayList<>();

    // Exigido pelo Hibernate.
    protected Profissional() {
    }

    public Profissional(String nome, String especialidade, String registroProfissional) {
        this.nome = nome;
        this.especialidade = especialidade;
        this.registroProfissional = registroProfissional;
    }

    // Usado pelo PUT: troca os dados, o id continua o mesmo.
    public void atualizar(String nome, String especialidade, String registroProfissional) {
        this.nome = nome;
        this.especialidade = especialidade;
        this.registroProfissional = registroProfissional;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public String getRegistroProfissional() {
        return registroProfissional;
    }
}
