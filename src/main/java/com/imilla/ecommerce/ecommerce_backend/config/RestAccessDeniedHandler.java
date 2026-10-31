package com.imilla.ecommerce.ecommerce_backend.config;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

/**
 * Responde con JSON y estado 403 cuando un usuario autenticado no posee los
 * permisos requeridos para el recurso solicitado.
 *
 * <p>
 * Al igual que el punto de entrada de autenticacion, este handler opera dentro
 * de la cadena de filtros de seguridad y por eso escribe la respuesta JSON de
 * forma directa en lugar de delegar en el {@code GlobalExceptionHandler}.
 * </p>
 *
 * @author Diego-Lucar
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(RestAccessDeniedHandler.class);

    private final JsonMapper jsonMapper;

    /**
     * Escribe una respuesta 403 con cuerpo JSON.
     *
     * @param request              peticion HTTP entrante
     * @param response             respuesta HTTP que se modifica
     * @param accessDeniedException excepcion que origino el denegamiento
     * @throws IOException si la escritura de la respuesta falla
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        log.debug("Acceso denegado para {} {}: {}",
                request.getMethod(), request.getRequestURI(), accessDeniedException.getMessage());

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(jsonMapper.writeValueAsString(
                Map.of("message", "No tiene permisos para acceder a este recurso")));
    }
}
