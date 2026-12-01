package br.com.mascoteuniversitario.controller;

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

import br.com.mascoteuniversitario.model.Partida;
import br.com.mascoteuniversitario.model.ParticipacaoCompeticao;
import br.com.mascoteuniversitario.repository.PartidaRepository;
import br.com.mascoteuniversitario.repository.ParticipacaoCompeticaoRepository;

class PartidaControllerTest {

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

        List<Map<String, Object>> resultado = controller.listar();

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).get("id"));
        assertEquals(20L, resultado.get(0).get("participacaoMandanteId"));
        assertEquals(30L, resultado.get(0).get("participacaoVisitanteId"));
        assertEquals("AGENDADA", resultado.get(0).get("status"));
        assertNull(resultado.get(0).get("placarMandante"));
        assertNull(resultado.get(0).get("placarVisitante"));
    }

    @Test
    void naoDeveCadastrarPartidaComMesmaParticipacao() {
        PartidaRepository repository = mock(PartidaRepository.class);
        ParticipacaoCompeticaoRepository participacaoRepository =
                mock(ParticipacaoCompeticaoRepository.class);

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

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

        PartidaController controller =
                new PartidaController(repository, participacaoRepository);

        List<Map<String, Object>> resultado =
                controller.listarPorCompeticaoModalidade(7L);

        assertEquals(1, resultado.size());
        assertEquals("AGENDADA", resultado.get(0).get("status"));
        verify(repository).findByParticipacaoMandante_CompeticaoModalidade_Id(7L);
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
