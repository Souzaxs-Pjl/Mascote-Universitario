package br.com.mascoteuniversitario.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "partida")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participacao_mandante_id", nullable = false)
    private ParticipacaoCompeticao participacaoMandante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participacao_visitante_id", nullable = false)
    private ParticipacaoCompeticao participacaoVisitante;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    @Column(length = 150)
    private String local;

    @Column(nullable = false, length = 20)
    private String status = "AGENDADA";

    @Column(name = "placar_mandante")
    private Integer placarMandante;

    @Column(name = "placar_visitante")
    private Integer placarVisitante;

    public Partida() {
    }

    public Long getId() {
        return id;
    }

    public ParticipacaoCompeticao getParticipacaoMandante() {
        return participacaoMandante;
    }

    public void setParticipacaoMandante(ParticipacaoCompeticao participacaoMandante) {
        this.participacaoMandante = participacaoMandante;
    }

    public ParticipacaoCompeticao getParticipacaoVisitante() {
        return participacaoVisitante;
    }

    public void setParticipacaoVisitante(ParticipacaoCompeticao participacaoVisitante) {
        this.participacaoVisitante = participacaoVisitante;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getPlacarMandante() {
        return placarMandante;
    }

    public void setPlacarMandante(Integer placarMandante) {
        this.placarMandante = placarMandante;
    }

    public Integer getPlacarVisitante() {
        return placarVisitante;
    }

    public void setPlacarVisitante(Integer placarVisitante) {
        this.placarVisitante = placarVisitante;
    }
}
