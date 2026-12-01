package br.com.mascoteuniversitario.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import br.com.mascoteuniversitario.service.PartidaService;

class PartidaControllerTest {

    @Test
    void deveDelegarConsultaDePartidaAoService() {
        PartidaService service = mock(PartidaService.class);
        when(service.buscarPorId(15L))
                .thenReturn(ResponseEntity.ok(Map.of("id", 15L, "status", "AGENDADA")));

        PartidaController controller = new PartidaController(service);
        var resposta = controller.buscarPorId(15L);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertEquals(15L, resposta.getBody().get("id"));
        verify(service).buscarPorId(15L);
    }

    @Test
    void deveDelegarListagemAoService() {
        PartidaService service = mock(PartidaService.class);
        when(service.listar()).thenReturn(List.of(Map.of("id", 1L)));

        PartidaController controller = new PartidaController(service);

        assertEquals(1, controller.listar().size());
        verify(service).listar();
    }
}
