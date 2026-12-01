package br.com.mascoteuniversitario.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import br.com.mascoteuniversitario.model.RegraPontuacao;
import br.com.mascoteuniversitario.repository.CompeticaoModalidadeRepository;
import br.com.mascoteuniversitario.repository.RegraPontuacaoRepository;

class RegraPontuacaoControllerTest {

    @Test
    void deveConsultarRegraPadraoQuandoNaoExisteConfiguracao() {
        RegraPontuacaoRepository regraRepository = mock(RegraPontuacaoRepository.class);
        CompeticaoModalidadeRepository competicaoRepository =
                mock(CompeticaoModalidadeRepository.class);

        when(competicaoRepository.existsById(12L)).thenReturn(true);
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
        RegraPontuacao regra = new RegraPontuacao();
        regra.setTipoCalculo("PLACAR");
        regra.setPontosVitoria(4);
        regra.setPontosEmpate(2);
        regra.setPontosDerrota(1);

        when(competicaoRepository.existsById(7L)).thenReturn(true);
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
        when(competicaoRepository.existsById(99L)).thenReturn(false);

        RegraPontuacaoController controller =
                new RegraPontuacaoController(regraRepository, competicaoRepository);

        var resposta = controller.consultar(99L);

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }
}
