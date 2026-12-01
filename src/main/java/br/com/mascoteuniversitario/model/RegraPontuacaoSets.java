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
    name = "regra_pontuacao_sets",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_regra_pontuacao_sets_resultado",
            columnNames = {"regra_pontuacao_id", "sets_mandante", "sets_visitante"}
        )
    }
)
public class RegraPontuacaoSets {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regra_pontuacao_id", nullable = false)
    private RegraPontuacao regraPontuacao;

    @Column(name = "sets_mandante", nullable = false)
    private int setsMandante;

    @Column(name = "sets_visitante", nullable = false)
    private int setsVisitante;

    @Column(name = "pontos_mandante", nullable = false)
    private int pontosMandante;

    @Column(name = "pontos_visitante", nullable = false)
    private int pontosVisitante;

    public RegraPontuacaoSets() {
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

    public int getSetsMandante() {
        return setsMandante;
    }

    public void setSetsMandante(int setsMandante) {
        this.setsMandante = setsMandante;
    }

    public int getSetsVisitante() {
        return setsVisitante;
    }

    public void setSetsVisitante(int setsVisitante) {
        this.setsVisitante = setsVisitante;
    }

    public int getPontosMandante() {
        return pontosMandante;
    }

    public void setPontosMandante(int pontosMandante) {
        this.pontosMandante = pontosMandante;
    }

    public int getPontosVisitante() {
        return pontosVisitante;
    }

    public void setPontosVisitante(int pontosVisitante) {
        this.pontosVisitante = pontosVisitante;
    }
}
