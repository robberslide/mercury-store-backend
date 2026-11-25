package cl.mercurystore.backend.dto;

/**
 * Respuesta del login y de la renovación.
 * token: JWT de acceso (vida corta) que va en el header Authorization.
 * refreshToken: JWT de renovación (vida larga) que sirve solo para pedir un token nuevo.
 */
public record AuthResponse(String token, String refreshToken, long expiraEn, UsuarioDTO usuario) {
}
