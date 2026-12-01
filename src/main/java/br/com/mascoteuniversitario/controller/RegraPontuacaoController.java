package br.com.mascoteuniversitario.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mascoteuniversitario.model.RegraPontuacao;
import br.com.mascoteuniversitario.repository.CompeticaoModalidadeRepository;
import br.com.mascoteuniversitario.repository.RegraPontuacaoRepository;

@RestController
@RequestMapping("/api/regras-pontuacao")
public class RegraPontuacaoController {

    private final RegraPontuacaoRepository regraRepository;
    private final CompeticaoModalidadeRepository competicaoModalidadeRepository;

    public RegraPontuacaoController(
            RegraPontuacaoRepository regraRepository,
            CompeticaoModalidadeRepository competicaoModalidadeRepository) {
        this.regraRepository = regraRepository;
        this.competicaoModalidadeRepository = competicaoModalidadeRepository;
    }

    @GetMapping("/{competicaoModalidadeId}")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> consultar(
            @PathVariable Long competicaoModalidadeId) {
        if (!competicaoModalidadeRepository.existsById(competicaoModalidadeId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Competição/modalidade não encontrada."));
        }

        Optional<RegraPontuacao> regraOptional = regraRepository
                .findByCompeticaoModalidade_Id(competicaoModalidadeId);

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("competicaoModalidadeId", competicaoModalidadeId);

        if (regraOptional.isPresent()) {
            RegraPontuacao regra = regraOptional.get();
            resposta.put("id", regra.getId());
            resposta.put("tipoCalculo", regra.getTipoCalculo());
            resposta.put("pontosVitoria", regra.getPontosVitoria());
            resposta.put("pontosEmpate", regra.getPontosEmpate());
            resposta.put("pontosDerrota", regra.getPontosDerrota());
        } else {
            resposta.put("id", null);
            resposta.put("tipoCalculo", "PLACAR");
            resposta.put("pontosVitoria", 3);
            resposta.put("pontosEmpate", 1);
            resposta.put("pontosDerrota", 0);
        }

        return ResponseEntity.ok(resposta);
    }
}
