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
    name = "partida_set",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_partida_set_numero",
            columnNames = {"partida_id", "numero_set"}
        )
    }
)
public class PartidaSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partida_id", nullable = false)
    private Partida partida;

    @Column(name = "numero_set", nullable = false)
    private int numeroSet;

    @Column(name = "pontos_mandante", nullable = false)
    private int pontosMandante;

    @Column(name = "pontos_visitante", nullable = false)
    private int pontosVisitante;

    public PartidaSet() {
    }

    public Long getId() {
        return id;
    }

    public Partida getPartida() {
        return partida;
    }

    public void setPartida(Partida partida) {
        this.partida = partida;
    }

    public int getNumeroSet() {
        return numeroSet;
    }

    public void setNumeroSet(int numeroSet) {
        this.numeroSet = numeroSet;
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
