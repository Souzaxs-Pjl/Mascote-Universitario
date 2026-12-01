package br.com.mascoteuniversitario.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mascoteuniversitario.model.CompeticaoModalidade;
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
        Optional<CompeticaoModalidade> competicaoOptional =
                competicaoModalidadeRepository.findById(competicaoModalidadeId);

        if (competicaoOptional.isEmpty()) {
            return erro("Competição/modalidade não encontrada.", HttpStatus.NOT_FOUND);
        }

        Optional<RegraPontuacao> regraOptional = regraRepository
                .findByCompeticaoModalidade_Id(competicaoModalidadeId);

        if (regraOptional.isPresent()) {
            return ResponseEntity.ok(converter(regraOptional.get()));
        }

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("competicaoModalidadeId", competicaoModalidadeId);
        resposta.put("id", null);
        resposta.put("tipoCalculo", "PLACAR");
        resposta.put("pontosVitoria", 3);
        resposta.put("pontosEmpate", 1);
        resposta.put("pontosDerrota", 0);
        return ResponseEntity.ok(resposta);
    }

    @PutMapping("/{competicaoModalidadeId}")
    @Transactional
    public ResponseEntity<Map<String, Object>> salvar(
            @PathVariable Long competicaoModalidadeId,
            @RequestBody Map<String, Object> dados) {
        Optional<CompeticaoModalidade> competicaoOptional =
                competicaoModalidadeRepository.findById(competicaoModalidadeId);

        if (competicaoOptional.isEmpty()) {
            return erro("Competição/modalidade não encontrada.", HttpStatus.NOT_FOUND);
        }

        String tipoCalculo = dados.get("tipoCalculo") == null
                ? "PLACAR"
                : dados.get("tipoCalculo").toString().trim().toUpperCase();

        if (!"PLACAR".equals(tipoCalculo)) {
            return erro(
                    "Por enquanto, somente o cálculo por placar está disponível. "
                            + "A pontuação por sets será habilitada na próxima etapa.",
                    HttpStatus.BAD_REQUEST);
        }

        try {
            int pontosVitoria = lerPontos(dados.get("pontosVitoria"));
            int pontosEmpate = lerPontos(dados.get("pontosEmpate"));
            int pontosDerrota = lerPontos(dados.get("pontosDerrota"));

            Optional<RegraPontuacao> regraOptional = regraRepository
                    .findByCompeticaoModalidade_Id(competicaoModalidadeId);

            RegraPontuacao regra = regraOptional.orElseGet(RegraPontuacao::new);
            regra.setCompeticaoModalidade(competicaoOptional.get());
            regra.setTipoCalculo("PLACAR");
            regra.setPontosVitoria(pontosVitoria);
            regra.setPontosEmpate(pontosEmpate);
            regra.setPontosDerrota(pontosDerrota);

            return ResponseEntity.ok(converter(regraRepository.save(regra)));

        } catch (IllegalArgumentException | NullPointerException e) {
            return erro(
                    "Informe pontos de vitória, empate e derrota como inteiros entre 0 e 100.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    private int lerPontos(Object valor) {
        if (valor == null) {
            throw new NullPointerException("Pontos ausentes");
        }

        int pontos = Integer.parseInt(valor.toString());
        if (pontos < 0 || pontos > 100) {
            throw new IllegalArgumentException("Pontos fora do intervalo");
        }
        return pontos;
    }

    private Map<String, Object> converter(RegraPontuacao regra) {
        Map<String, Object> resposta = new HashMap<>();
        resposta.put("id", regra.getId());
        resposta.put("competicaoModalidadeId",
                regra.getCompeticaoModalidade().getId());
        resposta.put("tipoCalculo", regra.getTipoCalculo());
        resposta.put("pontosVitoria", regra.getPontosVitoria());
        resposta.put("pontosEmpate", regra.getPontosEmpate());
        resposta.put("pontosDerrota", regra.getPontosDerrota());
        return resposta;
    }

    private ResponseEntity<Map<String, Object>> erro(String mensagem, HttpStatus status) {
        return ResponseEntity.status(status).body(Map.of("erro", mensagem));
    }
}
