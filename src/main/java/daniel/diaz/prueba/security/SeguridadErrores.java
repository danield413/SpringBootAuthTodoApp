package daniel.diaz.prueba.security;

import java.io.IOException;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import daniel.diaz.prueba.config.TraceIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SeguridadErrores implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(SeguridadErrores.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException ex) throws IOException {
        log.warn("{} {} -> 401 [NO_AUTENTICADO]: {}",
                request.getMethod(), request.getRequestURI(), ex.getMessage());
        response.setHeader("WWW-Authenticate", "Bearer");
        escribir(request, response, 401, "Unauthorized", "NO_AUTENTICADO",
                "Falta el token, o es inválido o expiró");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException ex) throws IOException {
        log.warn("{} {} -> 403 [ACCESO_DENEGADO]: {}",
                request.getMethod(), request.getRequestURI(), ex.getMessage());
        escribir(request, response, 403, "Forbidden", "ACCESO_DENEGADO",
                "No tienes permiso para esta operación");
    }

    private void escribir(HttpServletRequest request, HttpServletResponse response,
            int status, String titulo, String codigo, String detalle) throws IOException {
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"type":"about:blank","title":"%s","status":%d,"detail":"%s",\
                "instance":"%s","codigo":"%s","traceId":"%s","timestamp":"%s"}"""
                .formatted(titulo, status, detalle, escapar(request.getRequestURI()),
                        codigo, MDC.get(TraceIdFilter.MDC_KEY), Instant.now()));
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}