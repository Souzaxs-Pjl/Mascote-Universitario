package br.com.mascoteuniversitario.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mascoteuniversitario.model.Partida;
import br.com.mascoteuniversitario.model.ParticipacaoCompeticao;
import br.com.mascoteuniversitario.repository.PartidaRepository;
import br.com.mascoteuniversitario.repository.ParticipacaoCompeticaoRepository;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaRepository partidaRepository;
    private final ParticipacaoCompeticaoRepository participacaoRepository;

    public PartidaController(
            PartidaRepository partidaRepository,
            ParticipacaoCompeticaoRepository participacaoRepository) {
        this.partidaRepository = partidaRepository;
        this.participacaoRepository = participacaoRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listar() {
        return partidaRepository.findAll()
                .stream()
                .map(this::converterParaResposta)
                .toList();
    }

    @GetMapping("/competicao-modalidade/{competicaoModalidadeId}")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listarPorCompeticaoModalidade(
            @PathVariable Long competicaoModalidadeId) {
        return partidaRepository
                .findByParticipacaoMandante_CompeticaoModalidade_Id(competicaoModalidadeId)
                .stream()
                .map(this::converterParaResposta)
                .toList();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> cadastrar(
            @RequestBody Map<String, Object> dados) {
        try {
            Long mandanteId = Long.valueOf(dados.get("participacaoMandanteId").toString());
            Long visitanteId = Long.valueOf(dados.get("participacaoVisitanteId").toString());

            ResponseEntity<Map<String, Object>> validacao =
                    validarParticipacoes(mandanteId, visitanteId);
            if (validacao != null) {
                return validacao;
            }

            ParticipacaoCompeticao mandante =
                    participacaoRepository.findById(mandanteId).orElseThrow();
            ParticipacaoCompeticao visitante =
                    participacaoRepository.findById(visitanteId).orElseThrow();

            Partida partida = new Partida();
            partida.setParticipacaoMandante(mandante);
            partida.setParticipacaoVisitante(visitante);
            aplicarDadosAgendamento(partida, dados);
            partida.setStatus("AGENDADA");

            Partida salva = partidaRepository.save(partida);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(converterParaResposta(salva));

        } catch (NullPointerException | NumberFormatException e) {
            return respostaErro(
                    "Informe os IDs das participações do mandante e do visitante.",
                    HttpStatus.BAD_REQUEST);
        } catch (java.time.format.DateTimeParseException e) {
            return respostaErro(
                    "Data e hora inválidas. Use o formato 2027-04-15T19:30:00.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Map<String, Object>> atualizar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> dados) {
        Optional<Partida> partidaOptional = partidaRepository.findById(id);

        if (partidaOptional.isEmpty()) {
            return respostaErro("Partida não encontrada.", HttpStatus.NOT_FOUND);
        }

        Partida partida = partidaOptional.get();

        if (!"AGENDADA".equals(partida.getStatus())) {
            return respostaErro(
                    "Somente partidas agendadas podem ser editadas.",
                    HttpStatus.CONFLICT);
        }

        try {
            Long mandanteId = Long.valueOf(dados.get("participacaoMandanteId").toString());
            Long visitanteId = Long.valueOf(dados.get("participacaoVisitanteId").toString());

            ResponseEntity<Map<String, Object>> validacao =
                    validarParticipacoes(mandanteId, visitanteId);
            if (validacao != null) {
                return validacao;
            }

            ParticipacaoCompeticao mandante =
                    participacaoRepository.findById(mandanteId).orElseThrow();
            ParticipacaoCompeticao visitante =
                    participacaoRepository.findById(visitanteId).orElseThrow();

            partida.setParticipacaoMandante(mandante);
            partida.setParticipacaoVisitante(visitante);
            aplicarDadosAgendamento(partida, dados);

            Partida salva = partidaRepository.save(partida);
            return ResponseEntity.ok(converterParaResposta(salva));

        } catch (NullPointerException | NumberFormatException e) {
            return respostaErro(
                    "Informe os IDs das participações do mandante e do visitante.",
                    HttpStatus.BAD_REQUEST);
        } catch (java.time.format.DateTimeParseException e) {
            return respostaErro(
                    "Data e hora inválidas. Use o formato 2027-04-15T19:30:00.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}/resultado")
    @Transactional
    public ResponseEntity<Map<String, Object>> finalizar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> dados) {
        Optional<Partida> partidaOptional = partidaRepository.findById(id);

        if (partidaOptional.isEmpty()) {
            return respostaErro("Partida não encontrada.", HttpStatus.NOT_FOUND);
        }

        Partida partida = partidaOptional.get();

        if (!"AGENDADA".equals(partida.getStatus())) {
            return respostaErro(
                    "Somente partidas agendadas podem ser finalizadas.",
                    HttpStatus.CONFLICT);
        }

        try {
            Integer placarMandante = lerPlacar(dados.get("placarMandante"));
            Integer placarVisitante = lerPlacar(dados.get("placarVisitante"));

            if (placarMandante < 0 || placarVisitante < 0) {
                return respostaErro(
                        "Os placares não podem ser negativos.",
                        HttpStatus.BAD_REQUEST);
            }

            partida.setPlacarMandante(placarMandante);
            partida.setPlacarVisitante(placarVisitante);
            partida.setStatus("FINALIZADA");

            Partida salva = partidaRepository.save(partida);
            return ResponseEntity.ok(converterParaResposta(salva));

        } catch (NullPointerException | NumberFormatException e) {
            return respostaErro(
                    "Informe os dois placares como números inteiros.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    private Integer lerPlacar(Object valor) {
        if (valor == null) {
            throw new NullPointerException("Placar ausente");
        }
        return Integer.valueOf(valor.toString());
    }

    private ResponseEntity<Map<String, Object>> validarParticipacoes(
            Long mandanteId, Long visitanteId) {
        if (mandanteId.equals(visitanteId)) {
            return respostaErro(
                    "Mandante e visitante devem ser diferentes.",
                    HttpStatus.BAD_REQUEST);
        }

        Optional<ParticipacaoCompeticao> mandanteOptional =
                participacaoRepository.findById(mandanteId);
        Optional<ParticipacaoCompeticao> visitanteOptional =
                participacaoRepository.findById(visitanteId);

        if (mandanteOptional.isEmpty() || visitanteOptional.isEmpty()) {
            return respostaErro(
                    "Uma ou ambas as participações não foram encontradas.",
                    HttpStatus.NOT_FOUND);
        }

        ParticipacaoCompeticao mandante = mandanteOptional.get();
        ParticipacaoCompeticao visitante = visitanteOptional.get();

        if (mandante.getEquipe().getId().equals(visitante.getEquipe().getId())) {
            return respostaErro(
                    "Uma equipe não pode jogar contra si mesma.",
                    HttpStatus.BAD_REQUEST);
        }

        if (!mandante.getCompeticaoModalidade().getId()
                .equals(visitante.getCompeticaoModalidade().getId())) {
            return respostaErro(
                    "As equipes devem estar inscritas na mesma competição e modalidade.",
                    HttpStatus.BAD_REQUEST);
        }

        return null;
    }

    private void aplicarDadosAgendamento(Partida partida, Map<String, Object> dados) {
        if (dados.get("dataHora") != null
                && !dados.get("dataHora").toString().isBlank()) {
            partida.setDataHora(LocalDateTime.parse(dados.get("dataHora").toString()));
        } else {
            partida.setDataHora(null);
        }

        if (dados.get("local") != null) {
            partida.setLocal(dados.get("local").toString());
        } else {
            partida.setLocal(null);
        }
    }

    private ResponseEntity<Map<String, Object>> respostaErro(
            String mensagem, HttpStatus status) {
        Map<String, Object> resposta = new HashMap<>();
        resposta.put("erro", mensagem);
        return ResponseEntity.status(status).body(resposta);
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