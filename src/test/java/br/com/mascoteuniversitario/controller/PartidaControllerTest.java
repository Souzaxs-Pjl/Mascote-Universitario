package br.com.mascoteuniversitario.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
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
}
