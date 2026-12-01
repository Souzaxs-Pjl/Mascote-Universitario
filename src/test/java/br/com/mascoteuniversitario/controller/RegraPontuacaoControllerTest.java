package br.com.mascoteuniversitario.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import br.com.mascoteuniversitario.model.CompeticaoModalidade;
import br.com.mascoteuniversitario.model.RegraPontuacao;
import br.com.mascoteuniversitario.repository.CompeticaoModalidadeRepository;
import br.com.mascoteuniversitario.repository.RegraPontuacaoRepository;

class RegraPontuacaoControllerTest {

    @Test
    void deveConsultarRegraPadraoQuandoNaoExisteConfiguracao() {
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);
        CompeticaoModalidadeRepository competicaoRepository =
                mock(CompeticaoModalidadeRepository.class);
        CompeticaoModalidade competicaoModalidade = mock(CompeticaoModalidade.class);
        when(competicaoModalidade.getId()).thenReturn(12L);
        when(competicaoRepository.findById(12L))
                .thenReturn(Optional.of(competicaoModalidade));
        when(regraRepository.findByCompeticaoModalidade_Id(12L))
                .thenReturn(Optional.empty());

        RegraPontuacaoController controller =
                new RegraPontuacaoController(regraRepository, competicaoRepository);

        var resposta = controller.consultar(12L);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Map<String, Object> dados = resposta.getBody();
        assertEquals(12L, dados.get("competicaoModalidadeId"));
        assertEquals("PLACAR", dados.get("tipoCalculo"));
        assertEquals(3, dados.get("pontosVitoria"));
        assertEquals(1, dados.get("pontosEmpate"));
        assertEquals(0, dados.get("pontosDerrota"));
    }

    @Test
    void deveConsultarRegraConfigurada() {
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);
        CompeticaoModalidadeRepository competicaoRepository =
                mock(CompeticaoModalidadeRepository.class);
        CompeticaoModalidade competicaoModalidade = mock(CompeticaoModalidade.class);
        when(competicaoModalidade.getId()).thenReturn(7L);
        when(competicaoRepository.findById(7L))
                .thenReturn(Optional.of(competicaoModalidade));

        RegraPontuacao regra = new RegraPontuacao();
        regra.setCompeticaoModalidade(competicaoModalidade);
        regra.setTipoCalculo("PLACAR");
        regra.setPontosVitoria(4);
        regra.setPontosEmpate(2);
        regra.setPontosDerrota(1);
        when(regraRepository.findByCompeticaoModalidade_Id(7L))
                .thenReturn(Optional.of(regra));

        RegraPontuacaoController controller =
                new RegraPontuacaoController(regraRepository, competicaoRepository);

        var resposta = controller.consultar(7L);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertEquals(4, resposta.getBody().get("pontosVitoria"));
        assertEquals(2, resposta.getBody().get("pontosEmpate"));
        assertEquals(1, resposta.getBody().get("pontosDerrota"));
    }

    @Test
    void deveRetornarNotFoundParaCompeticaoModalidadeInexistente() {
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);
        CompeticaoModalidadeRepository competicaoRepository =
                mock(CompeticaoModalidadeRepository.class);
        when(competicaoRepository.findById(99L)).thenReturn(Optional.empty());

        RegraPontuacaoController controller =
                new RegraPontuacaoController(regraRepository, competicaoRepository);

        var resposta = controller.consultar(99L);

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }

    @Test
    void deveCriarRegraComPontuacaoInformada() {
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);
        CompeticaoModalidadeRepository competicaoRepository =
                mock(CompeticaoModalidadeRepository.class);
        CompeticaoModalidade competicaoModalidade = mock(CompeticaoModalidade.class);
        when(competicaoModalidade.getId()).thenReturn(8L);
        when(competicaoRepository.findById(8L))
                .thenReturn(Optional.of(competicaoModalidade));
        when(regraRepository.findByCompeticaoModalidade_Id(8L))
                .thenReturn(Optional.empty());
        when(regraRepository.save(any(RegraPontuacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegraPontuacaoController controller =
                new RegraPontuacaoController(regraRepository, competicaoRepository);

        var resposta = controller.salvar(8L, Map.of(
                "tipoCalculo", "PLACAR",
                "pontosVitoria", 4,
                "pontosEmpate", 2,
                "pontosDerrota", 1));

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertEquals(4, resposta.getBody().get("pontosVitoria"));
        assertEquals(2, resposta.getBody().get("pontosEmpate"));
        assertEquals(1, resposta.getBody().get("pontosDerrota"));
        verify(regraRepository).save(any(RegraPontuacao.class));
    }

    @Test
    void naoDeveAceitarPontuacaoNegativa() {
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);
        CompeticaoModalidadeRepository competicaoRepository =
                mock(CompeticaoModalidadeRepository.class);
        when(competicaoRepository.findById(8L))
                .thenReturn(Optional.of(mock(CompeticaoModalidade.class)));

        RegraPontuacaoController controller =
                new RegraPontuacaoController(regraRepository, competicaoRepository);

        var resposta = controller.salvar(8L, Map.of(
                "pontosVitoria", -1,
                "pontosEmpate", 1,
                "pontosDerrota", 0));

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
    }
}
