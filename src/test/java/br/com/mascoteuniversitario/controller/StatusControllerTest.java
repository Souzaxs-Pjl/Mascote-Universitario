package br.com.mascoteuniversitario.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

class StatusControllerTest {

    @Test
    void deveRetornarStatusDaAplicacao() {
        StatusController controller = new StatusController();

        Map<String, String> resposta = controller.status();

        assertEquals("ok", resposta.get("status"));
        assertEquals("Mascote Universitario", resposta.get("aplicacao"));
    }
}
