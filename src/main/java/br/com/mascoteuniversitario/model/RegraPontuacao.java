package br.com.mascoteuniversitario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "regra_pontuacao")
public class RegraPontuacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competicao_modalidade_id", nullable = false, unique = true)
    private CompeticaoModalidade competicaoModalidade;

    @Column(name = "tipo_calculo", nullable = false, length = 20)
    private String tipoCalculo = "PLACAR";

    @Column(name = "pontos_vitoria", nullable = false)
    private int pontosVitoria = 3;

    @Column(name = "pontos_empate", nullable = false)
    private int pontosEmpate = 1;

    @Column(name = "pontos_derrota", nullable = false)
    private int pontosDerrota = 0;

    public RegraPontuacao() {
    }

    public Long getId() {
        return id;
    }

    public CompeticaoModalidade getCompeticaoModalidade() {
        return competicaoModalidade;
    }

    public void setCompeticaoModalidade(CompeticaoModalidade competicaoModalidade) {
        this.competicaoModalidade = competicaoModalidade;
    }

    public String getTipoCalculo() {
        return tipoCalculo;
    }

    public void setTipoCalculo(String tipoCalculo) {
        this.tipoCalculo = tipoCalculo;
    }

    public int getPontosVitoria() {
        return pontosVitoria;
    }

    public void setPontosVitoria(int pontosVitoria) {
        this.pontosVitoria = pontosVitoria;
    }

    public int getPontosEmpate() {
        return pontosEmpate;
    }

    public void setPontosEmpate(int pontosEmpate) {
        this.pontosEmpate = pontosEmpate;
    }

    public int getPontosDerrota() {
        return pontosDerrota;
    }

    public void setPontosDerrota(int pontosDerrota) {
        this.pontosDerrota = pontosDerrota;
    }
}
