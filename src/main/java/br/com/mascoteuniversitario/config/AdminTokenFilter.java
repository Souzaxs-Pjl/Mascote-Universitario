package br.com.mascoteuniversitario.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AdminTokenFilter extends OncePerRequestFilter {

    private final String adminToken;

    public AdminTokenFilter(@Value("${app.admin-token:}") String adminToken) {
        this.adminToken = adminToken == null ? "" : adminToken.trim();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        boolean writeRequest = "POST".equals(method)
                || "PUT".equals(method)
                || "PATCH".equals(method)
                || "DELETE".equals(method);

        if (!writeRequest) {
            return true;
        }

        String path = request.getServletPath();
        if (path == null || path.isBlank()) {
            path = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
        }

        return path == null || !("/api".equals(path) || path.startsWith("/api/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        if (adminToken.isEmpty()) {
            responderErro(response, HttpStatus.SERVICE_UNAVAILABLE,
                    "Operações administrativas não configuradas no servidor.");
            return;
        }

        String authorization = request.getHeader("Authorization");
        String tokenRecebido = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7).trim()
                : "";

        boolean valido = !tokenRecebido.isEmpty()
                && MessageDigest.isEqual(
                        adminToken.getBytes(StandardCharsets.UTF_8),
                        tokenRecebido.getBytes(StandardCharsets.UTF_8));

        if (!valido) {
            responderErro(response, HttpStatus.UNAUTHORIZED,
                    "Token administrativo ausente ou inválido.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void responderErro(
            HttpServletResponse response, HttpStatus status, String mensagem)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"erro\":\"" + mensagem + "\"}");
    }
}
