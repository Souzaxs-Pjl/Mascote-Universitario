package br.com.mascoteuniversitario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "criterio_desempate",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_criterio_desempate_ordem",
            columnNames = {"regra_pontuacao_id", "ordem"}
        ),
        @UniqueConstraint(
            name = "uk_criterio_desempate_codigo",
            columnNames = {"regra_pontuacao_id", "codigo"}
        )
    }
)
public class CriterioDesempate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regra_pontuacao_id", nullable = false)
    private RegraPontuacao regraPontuacao;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false, length = 40)
    private String codigo;

    public CriterioDesempate() {
    }

    public Long getId() {
        return id;
    }

    public RegraPontuacao getRegraPontuacao() {
        return regraPontuacao;
    }

    public void setRegraPontuacao(RegraPontuacao regraPontuacao) {
        this.regraPontuacao = regraPontuacao;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}
