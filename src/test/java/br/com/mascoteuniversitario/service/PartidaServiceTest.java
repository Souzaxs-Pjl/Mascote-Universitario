package br.com.mascoteuniversitario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import br.com.mascoteuniversitario.model.Equipe;
import br.com.mascoteuniversitario.model.Partida;
import br.com.mascoteuniversitario.model.ParticipacaoCompeticao;
import br.com.mascoteuniversitario.model.RegraPontuacao;
import br.com.mascoteuniversitario.repository.PartidaRepository;
import br.com.mascoteuniversitario.repository.ParticipacaoCompeticaoRepository;
import br.com.mascoteuniversitario.repository.RegraPontuacaoRepository;

class PartidaServiceTest {

    @Test
    void deveListarPartidasComDadosBasicos() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = mock(Partida.class);
        ParticipacaoCompeticao mandante = mock(ParticipacaoCompeticao.class);
        ParticipacaoCompeticao visitante = mock(ParticipacaoCompeticao.class);

        when(repository.findAll()).thenReturn(List.of(partida));
        when(partida.getId()).thenReturn(10L);
        when(partida.getParticipacaoMandante()).thenReturn(mandante);
        when(partida.getParticipacaoVisitante()).thenReturn(visitante);
        when(mandante.getId()).thenReturn(20L);
        when(visitante.getId()).thenReturn(30L);
        when(partida.getStatus()).thenReturn("AGENDADA");

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        List<Map<String, Object>> resultado = controller.listar();

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).get("id"));
        assertEquals(20L, resultado.get(0).get("participacaoMandanteId"));
        assertEquals(30L, resultado.get(0).get("participacaoVisitanteId"));
        assertEquals("AGENDADA", resultado.get(0).get("status"));
        assertEquals(0, resultado.get(0).get("placarMandante"));
        assertEquals(0, resultado.get(0).get("placarVisitante"));
    }

    @Test
    void naoDeveCadastrarPartidaComMesmaParticipacao() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        Map<String, Object> dados = Map.of(
                "participacaoMandanteId", 5,
                "participacaoVisitanteId", 5
        );

        var resposta = controller.cadastrar(dados);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
    }

    @Test
    void deveRetornarNotFoundAoAtualizarPartidaInexistente() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        when(repository.findById(999L)).thenReturn(Optional.empty());

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        var resposta = controller.atualizar(999L, Map.of());

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }

    @Test
    void deveFinalizarPartidaComPlacarValido() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();

        when(repository.findById(1L)).thenReturn(Optional.of(partida));
        when(repository.save(partida)).thenReturn(partida);

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        var resposta = controller.finalizar(1L, Map.of(
                "placarMandante", 3,
                "placarVisitante", 1
        ));

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertEquals(3, partida.getPlacarMandante());
        assertEquals(1, partida.getPlacarVisitante());
        assertEquals("FINALIZADA", partida.getStatus());
        verify(repository).save(partida);
    }

    @Test
    void naoDeveFinalizarPartidaComPlacarNegativo() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        when(repository.findById(1L)).thenReturn(Optional.of(partida));

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        var resposta = controller.finalizar(1L, Map.of(
                "placarMandante", -1,
                "placarVisitante", 0
        ));

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals("AGENDADA", partida.getStatus());
    }

    @Test
    void naoDeveFinalizarPartidaFinalizadaNovamente() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        partida.setStatus("FINALIZADA");
        when(repository.findById(1L)).thenReturn(Optional.of(partida));

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        var resposta = controller.finalizar(1L, Map.of(
                "placarMandante", 2,
                "placarVisitante", 2
        ));

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
    }


    @Test
    void deveRetornarNotFoundAoFinalizarPartidaInexistente() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        when(repository.findById(404L)).thenReturn(Optional.empty());

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        var resposta = controller.finalizar(404L, Map.of(
                "placarMandante", 1,
                "placarVisitante", 0
        ));

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }

    @Test
    void naoDeveFinalizarPartidaSemOsDoisPlacar() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        when(repository.findById(1L)).thenReturn(Optional.of(partida));

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        var resposta = controller.finalizar(1L, Map.of(
                "placarMandante", 1
        ));

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals("AGENDADA", partida.getStatus());
    }

    @Test
    void deveListarPartidasPorCompeticaoModalidade() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        when(repository.findByParticipacaoMandante_CompeticaoModalidade_Id(7L))
                .thenReturn(List.of(partida));

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        List<Map<String, Object>> resultado =
                controller.listarPorCompeticaoModalidade(7L);

        assertEquals(1, resultado.size());
        assertEquals("AGENDADA", resultado.get(0).get("status"));
        verify(repository).findByParticipacaoMandante_CompeticaoModalidade_Id(7L);
    }

    @Test
    void deveCalcularClassificacaoComPartidaFinalizada() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);

        Equipe equipeCasa = mock(Equipe.class);
        Equipe equipeVisitante = mock(Equipe.class);
        Equipe equipeSemJogo = mock(Equipe.class);
        ParticipacaoCompeticao casa = mock(ParticipacaoCompeticao.class);
        ParticipacaoCompeticao visitante = mock(ParticipacaoCompeticao.class);
        ParticipacaoCompeticao semJogo = mock(ParticipacaoCompeticao.class);
        Partida partida = new Partida();

        when(equipeCasa.getId()).thenReturn(101L);
        when(equipeCasa.getNome()).thenReturn("Equipe Casa");
        when(equipeVisitante.getId()).thenReturn(202L);
        when(equipeVisitante.getNome()).thenReturn("Equipe Visitante");
        when(equipeSemJogo.getId()).thenReturn(303L);
        when(equipeSemJogo.getNome()).thenReturn("Equipe Sem Jogo");
        when(casa.getEquipe()).thenReturn(equipeCasa);
        when(visitante.getEquipe()).thenReturn(equipeVisitante);
        when(semJogo.getEquipe()).thenReturn(equipeSemJogo);
        when(participacaoRepository.findByCompeticaoModalidade_Id(9L))
                .thenReturn(List.of(casa, visitante, semJogo));

        partida.setParticipacaoMandante(casa);
        partida.setParticipacaoVisitante(visitante);
        partida.setPlacarMandante(2);
        partida.setPlacarVisitante(0);
        partida.setStatus("FINALIZADA");

        when(repository.findByParticipacaoMandante_CompeticaoModalidade_Id(9L))
                .thenReturn(List.of(partida));

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, null);

        List<Map<String, Object>> tabela = controller.classificacao(9L);

        assertEquals(3, tabela.size());
        Map<String, Object> linhaCasa = tabela.stream()
                .filter(linha -> "Equipe Casa".equals(linha.get("equipe")))
                .findFirst().orElseThrow();
        Map<String, Object> linhaVisitante = tabela.stream()
                .filter(linha -> "Equipe Visitante".equals(linha.get("equipe")))
                .findFirst().orElseThrow();
        Map<String, Object> linhaSemJogo = tabela.stream()
                .filter(linha -> "Equipe Sem Jogo".equals(linha.get("equipe")))
                .findFirst().orElseThrow();

        assertEquals(3, linhaCasa.get("pontos"));
        assertEquals(1, linhaCasa.get("vitorias"));
        assertEquals(2, linhaCasa.get("golsMarcados"));
        assertEquals(0, linhaVisitante.get("pontos"));
        assertEquals(1, linhaVisitante.get("derrotas"));
        assertEquals(0, linhaSemJogo.get("jogos"));
        assertEquals(0, linhaSemJogo.get("pontos"));
        assertEquals(0, linhaSemJogo.get("golsMarcados"));
    }

    @Test
    void deveUsarPontuacaoConfiguradaNaClassificacao() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);

        Equipe equipeCasa = mock(Equipe.class);
        Equipe equipeVisitante = mock(Equipe.class);
        ParticipacaoCompeticao casa = mock(ParticipacaoCompeticao.class);
        ParticipacaoCompeticao visitante = mock(ParticipacaoCompeticao.class);
        Partida partida = new Partida();
        RegraPontuacao regra = new RegraPontuacao();
        regra.setTipoCalculo("PLACAR");
        regra.setPontosVitoria(5);
        regra.setPontosEmpate(2);
        regra.setPontosDerrota(0);

        when(equipeCasa.getId()).thenReturn(1L);
        when(equipeCasa.getNome()).thenReturn("Casa");
        when(equipeVisitante.getId()).thenReturn(2L);
        when(equipeVisitante.getNome()).thenReturn("Visitante");
        when(casa.getEquipe()).thenReturn(equipeCasa);
        when(visitante.getEquipe()).thenReturn(equipeVisitante);
        when(participacaoRepository.findByCompeticaoModalidade_Id(7L))
                .thenReturn(List.of(casa, visitante));
        when(regraRepository.findByCompeticaoModalidade_Id(7L))
                .thenReturn(Optional.of(regra));

        partida.setParticipacaoMandante(casa);
        partida.setParticipacaoVisitante(visitante);
        partida.setPlacarMandante(2);
        partida.setPlacarVisitante(1);
        partida.setStatus("FINALIZADA");
        when(repository.findByParticipacaoMandante_CompeticaoModalidade_Id(7L))
                .thenReturn(List.of(partida));

        PartidaService controller =
                new PartidaService(repository, participacaoRepository, regraRepository);

        List<Map<String, Object>> tabela = controller.classificacao(7L);

        Map<String, Object> linhaCasa = tabela.stream()
                .filter(linha -> "Casa".equals(linha.get("equipe")))
                .findFirst().orElseThrow();
        Map<String, Object> linhaVisitante = tabela.stream()
                .filter(linha -> "Visitante".equals(linha.get("equipe")))
                .findFirst().orElseThrow();

        assertEquals(5, linhaCasa.get("pontos"));
        assertEquals(0, linhaVisitante.get("pontos"));
    }


    @Test
    void deveConsultarPartidaPorIdentificador() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        when(repository.findById(1L)).thenReturn(Optional.of(partida));

        PartidaService service = new PartidaService(repository, participacaoRepository, null);

        var resposta = service.buscarPorId(1L);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertEquals("AGENDADA", resposta.getBody().get("status"));
    }

    @Test
    void naoDeveExcluirPartidaFinalizada() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        partida.setStatus("FINALIZADA");
        when(repository.findById(1L)).thenReturn(Optional.of(partida));

        PartidaService service = new PartidaService(repository, participacaoRepository, null);

        var resposta = service.excluir(1L);

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
    }

    @Test
    void deveExcluirPartidaAgendada() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);
        Partida partida = partidaAgendada();
        when(repository.findById(1L)).thenReturn(Optional.of(partida));

        PartidaService service = new PartidaService(repository, participacaoRepository, null);

        var resposta = service.excluir(1L);

        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());
        verify(repository).delete(partida);
    }

    private Partida partidaAgendada() {
        Partida partida = new Partida();
        ParticipacaoCompeticao mandante = mock(ParticipacaoCompeticao.class);
        ParticipacaoCompeticao visitante = mock(ParticipacaoCompeticao.class);
        when(mandante.getId()).thenReturn(11L);
        when(visitante.getId()).thenReturn(12L);
        partida.setParticipacaoMandante(mandante);
        partida.setParticipacaoVisitante(visitante);
        partida.setStatus("AGENDADA");
        return partida;
    }
}
