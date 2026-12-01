package br.com.mascoteuniversitario.model;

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
    name = "participacao_competicao",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_participacao_equipe_modalidade",
            columnNames = {"equipe_id", "competicao_modalidade_id"}
        )
    }
)
public class ParticipacaoCompeticao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipe_id", nullable = false)
    private Equipe equipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competicao_modalidade_id", nullable = false)
    private CompeticaoModalidade competicaoModalidade;

    public ParticipacaoCompeticao() {
    }

    public Long getId() {
        return id;
    }

    public Equipe getEquipe() {
        return equipe;
    }

    public void setEquipe(Equipe equipe) {
        this.equipe = equipe;
    }

    public CompeticaoModalidade getCompeticaoModalidade() {
        return competicaoModalidade;
    }

    public void setCompeticaoModalidade(CompeticaoModalidade competicaoModalidade) {
        this.competicaoModalidade = competicaoModalidade;
    }
}
