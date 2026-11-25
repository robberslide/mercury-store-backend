package cl.mercurystore.backend.security;

import cl.mercurystore.backend.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lee el header "Authorization: Bearer <token>" en cada petición.
 * Si el token es válido, busca al usuario en la BD (así un usuario eliminado
 * o con rol cambiado deja de tener acceso aunque su token siga vigente)
 * y lo deja registrado como autenticado con su rol.
 */
@Component
public class JwtFiltro extends OncePerRequestFilter {

    public static final String ATRIBUTO_TOKEN_INVALIDO = "tokenInvalido";

    private final JwtService jwtService;
    private final UsuarioRepository usuarios;

    public JwtFiltro(JwtService jwtService, UsuarioRepository usuarios) {
        this.jwtService = jwtService;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            jwtService.validar(token, JwtService.TIPO_ACCESO)
                    .flatMap(usuarios::findById)
                    .ifPresentOrElse(usuario -> {
                        UsuarioSesion sesion = UsuarioSesion.desde(usuario);
                        var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getTipo().name()));
                        var autenticacion = new UsernamePasswordAuthenticationToken(sesion, null, autoridades);
                        SecurityContextHolder.getContext().setAuthentication(autenticacion);
                    }, () -> request.setAttribute(ATRIBUTO_TOKEN_INVALIDO, true));
        }
        cadena.doFilter(request, response);
    }
}
