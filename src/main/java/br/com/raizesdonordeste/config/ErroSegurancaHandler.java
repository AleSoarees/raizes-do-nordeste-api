package br.com.raizesdonordeste.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Responde 401 e 403 no JSON de erro padrão para as falhas que acontecem antes do controller
 * (token ausente ou inválido, perfil sem permissão).
 */
@Component
public class ErroSegurancaHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        escrever(response, 401, "NAO_AUTENTICADO", "Token ausente, inválido ou expirado.", request.getRequestURI());
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        escrever(response, 403, "ACESSO_NEGADO", "O perfil informado não pode executar esta operação.",
                request.getRequestURI());
    }

    private void escrever(HttpServletResponse response, int status, String erro, String mensagem, String caminho)
            throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String json = "{\"error\":\"" + erro + "\",\"message\":\"" + escapar(mensagem)
                + "\",\"details\":[],\"timestamp\":\"" + Instant.now() + "\",\"path\":\"" + escapar(caminho) + "\"}";
        response.getWriter().write(json);
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
