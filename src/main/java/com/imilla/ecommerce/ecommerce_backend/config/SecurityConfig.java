package com.imilla.ecommerce.ecommerce_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.imilla.ecommerce.ecommerce_backend.jwt.JwtAuthenticationFilter;
import com.imilla.ecommerce.ecommerce_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Configuracion principal de Spring Security.
 *
 * <p>
 * La aplicacion trabaja sin sesiones ({@code STATELESS}): el unico transporte
 * de autenticacion es el header {@code Authorization: Bearer} procesado por
 * {@link JwtAuthenticationFilter}. Las respuestas de error de seguridad se
 * emiten en formato JSON para que el cliente Angular pueda interpretarlas.
 * </p>
 *
 * @author Diego-Lucar
 * @since 1.0
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    /**
     * Construye la cadena de filtros de seguridad de la aplicacion.
     *
     * <p>
     * {@code jwtAuthenticationFilter} se declara como parametro del metodo en
     * lugar de campo: el filtro depende de {@code UserDetailsService}, que a su
     * vez se define aqui, de modo que inyectarlo en el constructor generaria
     * una dependencia circular.
     * </p>
     *
     * @param http                    configurador de la cadena de filtros
     * @param jwtAuthenticationFilter filtro que valida el token JWT
     * @return cadena de filtros configurada
     * @throws Exception si la configuracion de seguridad falla
     */
    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // Preflight y documentación
                        .requestMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                "/error",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**")
                        .permitAll()

                        // Catálogo público: GET de productos, variantes, categorías,
                        // subcategorías, colores, tallas, banners e imágenes.
                        .requestMatchers(HttpMethod.GET,
                                "/api/products/**",
                                "/api/categories/**",
                                "/api/products/*/variants/**",
                                "/api/categories/*/subcategories/**",
                                "/api/colors/**",
                                "/api/sizes/**",
                                "/api/banners/**",
                                "/api/images/**")
                        .permitAll()

                        // Administración del catálogo: productos y variantes.
                        .requestMatchers(HttpMethod.POST,
                                "/api/products/**",
                                "/api/products/*/variants/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/products/**",
                                "/api/products/*/variants/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/products/**",
                                "/api/products/*/variants/**")
                        .hasRole("ADMIN")

                        // Administración del catálogo: categorías y subcategorías.
                        .requestMatchers(HttpMethod.POST,
                                "/api/categories/**",
                                "/api/categories/*/subcategories/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/categories/**",
                                "/api/categories/*/subcategories/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/categories/**",
                                "/api/categories/*/subcategories/**")
                        .hasRole("ADMIN")

                        // Administración del catálogo: colores, tallas, banners e imágenes.
                        .requestMatchers(HttpMethod.POST,
                                "/api/colors/**",
                                "/api/sizes/**",
                                "/api/banners/**",
                                "/api/images/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/colors/**",
                                "/api/sizes/**",
                                "/api/banners/**",
                                "/api/images/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/banners/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/colors/**",
                                "/api/sizes/**",
                                "/api/banners/**",
                                "/api/images/**")
                        .hasRole("ADMIN")

                        // Direcciones: cualquier usuario autenticado. Este matcher debe
                        // preceder al de /api/users/**.
                        .requestMatchers("/api/users/*/addresses/**")
                        .authenticated()

                        // Pedidos: cualquier usuario autenticado crea y consulta los
                        // suyos; el email del titular lo resuelve el servicio desde el
                        // token. La gestion completa (listar todos, historial y cambio
                        // de estado) es exclusiva de administracion.
                        .requestMatchers(HttpMethod.POST,"/api/orders/preview").permitAll()
                        .requestMatchers("/api/orders/**")
                        .authenticated()
                        .requestMatchers("/api/admin/orders/**")
                        .hasRole("ADMIN")

                        // Perfil del usuario autenticado y administración de usuarios.
                        .requestMatchers("/api/auth/me")
                        .authenticated()
                        .requestMatchers("/api/users/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/admin/dashboard/**")
                        .hasRole("ADMIN")
                        // Ninguna ruta nueva queda expuesta por defecto.
                        .anyRequest()
                        .denyAll())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * Expone el {@code AuthenticationManager} global como bean.
     *
     * <p>
     * Sin este bean la aplicacion no arranca: {@code AuthService} lo inyecta y
     * Spring Boot 4 / Spring Security 7 no lo publican automaticamente.
     * </p>
     *
     * @param configuration configuracion global de autenticacion
     * @return el {@code AuthenticationManager} construido con los beans de
     *         {@code UserDetailsService} y {@code PasswordEncoder}
     * @throws Exception si la construccion del administrador falla
     */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Proveedor de codificacion de contrasenas de la aplicacion.
     *
     * @return codificador BCrypt
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Carga de usuarios a partir del correo electronico.
     *
     * @param userRepository repositorio de usuarios
     * @return servicio de detalles de usuario que normaliza el email
     */
    @Bean
    UserDetailsService userDetailsService(UserRepository userRepository) {
        return email -> userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

}
