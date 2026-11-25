package cl.mercurystore.backend.config;

import cl.mercurystore.backend.security.JwtFiltro;
import cl.mercurystore.backend.security.RespuestasSeguridad;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.springframework.http.HttpMethod.*;

/**
 * Seguridad de la API.
 * - Sin sesiones en el servidor (STATELESS): cada petición trae su JWT.
 * - CSRF desactivado porque no se usan cookies de sesión.
 * - CORS: solo el frontend configurado puede llamar a la API desde el navegador.
 * - Reglas por ruta y rol aquí; reglas finas con @PreAuthorize en los controllers.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ADMIN = "Administrador";
    private static final String VENDEDOR = "Vendedor";

    @Value("${app.cors.origenes}")
    private List<String> origenesPermitidos;

    @Bean
    public SecurityFilterChain cadenaSeguridad(HttpSecurity http, JwtFiltro jwtFiltro,
                                               RespuestasSeguridad respuestas) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h.frameOptions(f -> f.sameOrigin())) // consola H2
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(respuestas.sinAutenticar())
                        .accessDeniedHandler(respuestas.sinPermiso()))
                .authorizeHttpRequests(auth -> auth
                        // Documentación y consola de la BD
                        .requestMatchers(ant("/swagger-ui/**"), ant("/swagger-ui.html"), ant("/v3/api-docs/**"), ant("/h2-console/**")).permitAll()
                        // Autenticación
                        .requestMatchers(ant(POST, "/api/auth/login"), ant(POST, "/api/auth/registro"), ant(POST, "/api/auth/refresh")).permitAll()
                        // Catálogo público
                        .requestMatchers(ant(GET, "/api/productos/**"), ant(GET, "/api/cupones/**"), ant(GET, "/api/usuarios/existe-correo")).permitAll()
                        // Gestión de productos y usuarios: solo Administrador
                        .requestMatchers(ant("/api/productos/**"), ant("/api/usuarios/**"), ant("/api/admin/**")).hasRole(ADMIN)
                        // Órdenes: el listado general y el cambio de estado son para el personal
                        .requestMatchers(ant(GET, "/api/ordenes"), ant(PATCH, "/api/ordenes/*/estado")).hasAnyRole(ADMIN, VENDEDOR)
                        // Todo lo demás exige sesión
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** El filtro JWT solo debe correr dentro de la cadena de seguridad, no como filtro suelto del servidor. */
    @Bean
    public FilterRegistrationBean<JwtFiltro> noRegistrarJwtFiltroDosVeces(JwtFiltro filtro) {
        FilterRegistrationBean<JwtFiltro> registro = new FilterRegistrationBean<>(filtro);
        registro.setEnabled(false);
        return registro;
    }

    private static AntPathRequestMatcher ant(String patron) {
        return AntPathRequestMatcher.antMatcher(patron);
    }

    private static AntPathRequestMatcher ant(HttpMethod metodo, String patron) {
        return AntPathRequestMatcher.antMatcher(metodo, patron);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origenesPermitidos);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", cors);
        return fuente;
    }
}
