package cl.mercurystore.backend.security;

import cl.mercurystore.backend.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

/**
 * Genera y verifica los JWT.
 * - Token de ACCESO: vida corta (30 min por defecto). Va en cada petición.
 * - Token de RENOVACIÓN: vida larga (7 días). Solo sirve en /api/auth/refresh
 *   para obtener un par nuevo sin volver a pedir la contraseña.
 * Ambos van firmados con HMAC-SHA256: si alguien cambia un solo carácter
 * (por ejemplo el rol), la firma deja de coincidir y el token se rechaza.
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESO = "acceso";
    public static final String TIPO_RENOVACION = "renovacion";

    private final SecretKey clave;
    private final long minutosAcceso;
    private final long diasRenovacion;

    public JwtService(@Value("${app.jwt.secreto}") String secreto,
                      @Value("${app.jwt.minutos-acceso:30}") long minutosAcceso,
                      @Value("${app.jwt.dias-renovacion:7}") long diasRenovacion) {
        if (secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secreto debe tener al menos 32 caracteres.");
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutosAcceso = minutosAcceso;
        this.diasRenovacion = diasRenovacion;
    }

    public String generarAcceso(Usuario usuario) {
        return generar(usuario, TIPO_ACCESO, minutosAcceso * 60_000L);
    }

    public String generarRenovacion(Usuario usuario) {
        return generar(usuario, TIPO_RENOVACION, diasRenovacion * 24L * 60 * 60_000L);
    }

    /** Segundos de vida del token de acceso (el frontend lo usa para renovarlo antes). */
    public long segundosAcceso() {
        return minutosAcceso * 60;
    }

    private String generar(Usuario usuario, String tipo, long duracionMs) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getRun())
                .claim("correo", usuario.getCorreo())
                .claim("rol", usuario.getTipo().name())
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    /**
     * Devuelve el RUN del token si la firma es válida, no venció y es del tipo pedido.
     * Cualquier problema (firma, vencimiento, formato) devuelve vacío.
     */
    public Optional<String> validar(String token, String tipoEsperado) {
        try {
            Claims claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
            if (!tipoEsperado.equals(claims.get("tipo", String.class))) return Optional.empty();
            return Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
