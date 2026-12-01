package br.com.mascoteuniversitario.controller;

import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mascoteuniversitario.model.Partida;
import br.com.mascoteuniversitario.repository.PartidaRepository;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaRepository partidaRepository;

    public PartidaController(PartidaRepository partidaRepository) {
        this.partidaRepository = partidaRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listar() {
        return partidaRepository.findAll()
                .stream()
                .map(this::converterParaResposta)
                .toList();
    }

    private Map<String, Object> converterParaResposta(Partida partida) {
        return Map.ofEntries(
                Map.entry("id", partida.getId()),
                Map.entry("participacaoMandanteId",
                        partida.getParticipacaoMandante().getId()),
                Map.entry("participacaoVisitanteId",
                        partida.getParticipacaoVisitante().getId()),
                Map.entry("dataHora", partida.getDataHora()),
                Map.entry("local", partida.getLocal()),
                Map.entry("status", partida.getStatus()),
                Map.entry("placarMandante", partida.getPlacarMandante()),
                Map.entry("placarVisitante", partida.getPlacarVisitante())
        );
    }
}
