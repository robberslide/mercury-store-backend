package cl.mercurystore.backend.service;

import cl.mercurystore.backend.dto.AuthResponse;
import cl.mercurystore.backend.dto.UsuarioDTO;
import cl.mercurystore.backend.entity.Usuario;
import cl.mercurystore.backend.repository.UsuarioRepository;
import cl.mercurystore.backend.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Inicio de sesión y renovación de tokens. */
@Service
public class AuthService {

    private static final String CREDENCIALES_MALAS = "El correo o la contraseña no coinciden con ninguna cuenta.";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(String correo, String password) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(correo.trim())
                .filter(u -> encoder.matches(password, u.getPasswordHash()))
                // Mismo mensaje si falla el correo o la clave: no revela qué cuentas existen
                .orElseThrow(() -> new BadCredentialsException(CREDENCIALES_MALAS));
        return emitir(usuario);
    }

    /** Cambia un token de renovación válido por un par nuevo (rotación). */
    @Transactional(readOnly = true)
    public AuthResponse renovar(String refreshToken) {
        Usuario usuario = jwt.validar(refreshToken, JwtService.TIPO_RENOVACION)
                .flatMap(usuarios::findById)
                .orElseThrow(() -> new BadCredentialsException("Tu sesión expiró. Vuelve a iniciar sesión."));
        return emitir(usuario);
    }

    private AuthResponse emitir(Usuario usuario) {
        return new AuthResponse(jwt.generarAcceso(usuario), jwt.generarRenovacion(usuario),
                jwt.segundosAcceso(), UsuarioDTO.desde(usuario));
    }
}
