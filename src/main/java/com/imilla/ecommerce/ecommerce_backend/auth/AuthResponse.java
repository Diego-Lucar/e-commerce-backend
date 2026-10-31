package com.imilla.ecommerce.ecommerce_backend.auth;

import com.imilla.ecommerce.ecommerce_backend.dto.response.UserResponseDTO;

import lombok.Builder;

/**
 * Respuesta JSON de los endpoints de autenticacion.
 *
 * @param token JWT firmado que el cliente debe enviar en el header
 *              {@code Authorization: Bearer}
 * @param expiresIn duracion del token en segundos
 * @param user datos publicos del usuario autenticado (sin contrasena)
 */
@Builder
public record AuthResponse(
        String token,
        long expiresIn,
        UserResponseDTO user
) {
}
