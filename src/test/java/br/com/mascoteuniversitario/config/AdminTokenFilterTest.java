package br.com.mascoteuniversitario.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class AdminTokenFilterTest {

    @Test
    void deveBloquearEscritaSemToken() throws Exception {
        AdminTokenFilter filter = new AdminTokenFilter("segredo-teste");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/equipes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());
    }

    @Test
    void devePermitirEscritaComTokenValido() throws Exception {
        AdminTokenFilter filter = new AdminTokenFilter("segredo-teste");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/equipes");
        request.addHeader("Authorization", "Bearer segredo-teste");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
    }

    @Test
    void deveBloquearEscritaQuandoTokenDoServidorNaoFoiConfigurado() throws Exception {
        AdminTokenFilter filter = new AdminTokenFilter("");
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/partidas/1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(503, response.getStatus());
        assertNull(chain.getRequest());
    }

    @Test
    void deveProtegerEscritaQuandoAplicacaoUsaContextPath() throws Exception {
        AdminTokenFilter filter = new AdminTokenFilter("");
        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/app/api/equipes");
        request.setContextPath("/app");
        request.setServletPath("/api/equipes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(503, response.getStatus());
        assertNull(chain.getRequest());
    }
}
