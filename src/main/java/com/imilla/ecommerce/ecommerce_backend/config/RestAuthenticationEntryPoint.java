package com.imilla.ecommerce.ecommerce_backend.config;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

/**
 * Responde con JSON y estado 401 cuando una peticion carece de credenciales
 * o presenta un token invalido.
 *
 * <p>
 * Los errores de autenticacion ocurren dentro de la cadena de filtros de
 * seguridad, antes del {@code DispatcherServlet}, por lo que nunca llegan al
 * {@code GlobalExceptionHandler}. Este punto de entrada garantiza que el
 * cliente (Angular) reciba siempre una respuesta JSON legible.
 * </p>
 *
 * @author Diego-Lucar
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log = LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);

    private final JsonMapper jsonMapper;

    /**
     * Escribe una respuesta 401 con cuerpo JSON.
     *
     * @param request         peticion HTTP entrante
     * @param response        respuesta HTTP que se modifica
     * @param authException   excepcion de autenticacion que origino el rechazo
     * @throws IOException si la escritura de la respuesta falla
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        log.debug("Autenticacion fallida para {} {}: {}",
                request.getMethod(), request.getRequestURI(), authException.getMessage());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.getWriter().write(jsonMapper.writeValueAsString(
                Map.of("message", "No autenticado o token invalido")));
    }
}
