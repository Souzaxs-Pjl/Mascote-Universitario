package br.com.mascoteuniversitario.controller;

import java.util.HashMap;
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
        Map<String, Object> resposta = new HashMap<>();

        resposta.put("id", partida.getId());
        resposta.put("participacaoMandanteId",
                partida.getParticipacaoMandante().getId());
        resposta.put("participacaoVisitanteId",
                partida.getParticipacaoVisitante().getId());
        resposta.put("dataHora", partida.getDataHora());
        resposta.put("local", partida.getLocal());
        resposta.put("status", partida.getStatus());
        resposta.put("placarMandante", partida.getPlacarMandante());
        resposta.put("placarVisitante", partida.getPlacarVisitante());

        return resposta;
    }
}
