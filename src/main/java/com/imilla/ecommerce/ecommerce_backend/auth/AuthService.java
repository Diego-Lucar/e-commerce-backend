package com.imilla.ecommerce.ecommerce_backend.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.LoginRequestDto;
import com.imilla.ecommerce.ecommerce_backend.dto.request.RegisterRequestDto;
import com.imilla.ecommerce.ecommerce_backend.dto.response.UserResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.User;
import com.imilla.ecommerce.ecommerce_backend.entity.Role;
import com.imilla.ecommerce.ecommerce_backend.exception.EmailAlreadyExistsException;
import com.imilla.ecommerce.ecommerce_backend.jwt.JwtService;
import com.imilla.ecommerce.ecommerce_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Autentica al usuario y genera un token JWT.
     *
     * <p>
     * El usuario se toma del resultado de la autenticacion, por lo que no se
     * necesita una segunda consulta a la base de datos.
     * </p>
     *
     * @param request credenciales de acceso
     * @return respuesta con el token JWT, su expiracion y los datos del usuario
     * @throws AuthenticationException si las credenciales son invalidas
     */
    public AuthResponse login(LoginRequestDto request) {
        String email = request.email().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = (User) authentication.getPrincipal();
        String token = jwtService.getToken(user);
        return AuthResponse.builder()
                .token(token)
                .expiresIn(jwtService.getExpirationInSeconds())
                .user(toUserResponseDTO(user))
                .build();
    }

    /**
     * Registra un nuevo usuario con rol {@code USER} y genera su token JWT.
     *
     * @param request datos del usuario a registrar
     * @return respuesta con el token JWT, su expiracion y los datos del usuario
     * @throws EmailAlreadyExistsException si el email ya esta registrado
     */
    @Transactional 
    public AuthResponse register(RegisterRequestDto request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        var user = new User();
        user.setName(request.name().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone().trim());
        if (userRepository.count()==0) {
            user.setRole(Role.ADMIN);
        }else{
            user.setRole(Role.USER);
        }
        User savedUser = userRepository.save(user);
        String token = jwtService.getToken(savedUser);

        return AuthResponse.builder()
                .token(token)
                .expiresIn(jwtService.getExpirationInSeconds())
                .user(toUserResponseDTO(savedUser))
                .build();
    }

    /**
     * Convierte una entidad {@link User} a su DTO de respuesta.
     *
     * <p>
     * La contrasena nunca se incluye en el resultado.
     * </p>
     *
     * @param user entidad a convertir
     * @return DTO con los datos publicos del usuario
     */
    private UserResponseDTO toUserResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole());
    }

}
