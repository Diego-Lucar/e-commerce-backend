package com.imilla.ecommerce.ecommerce_backend.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.LoginRequestDto;
import com.imilla.ecommerce.ecommerce_backend.dto.request.RegisterRequestDto;
import com.imilla.ecommerce.ecommerce_backend.dto.response.UserResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Autentica al usuario y devuelve su token JWT.
     *
     * @param request credenciales de acceso
     * @return respuesta 200 con el token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Registra un nuevo usuario y devuelve su token JWT.
     *
     * @param request datos del usuario a registrar
     * @return respuesta 201 con el token
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /**
     * Devuelve el perfil del usuario autenticado.
     *
     * <p>
     * Requiere el header {@code Authorization: Bearer} con un token valido;
     * sin el o con uno invalido, el punto de entrada de seguridad responde 401.
     * </p>
     *
     * @param user usuario autenticado extraido del contexto de seguridad por
     *             el filtro JWT
     * @return respuesta 200 con los datos publicos del usuario
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole()));
    }

}
