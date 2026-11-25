package cl.mercurystore.backend.security;

import cl.mercurystore.backend.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Respuestas JSON para 401 (sin sesión o token inválido) y 403 (rol sin permiso). */
@Component
public class RespuestasSeguridad {

    private final ObjectMapper json;

    public RespuestasSeguridad(ObjectMapper json) {
        this.json = json;
    }

    public AuthenticationEntryPoint sinAutenticar() {
        return (request, response, excepcion) -> {
            boolean tokenMalo = request.getAttribute(JwtFiltro.ATRIBUTO_TOKEN_INVALIDO) != null;
            escribir(response, 401, tokenMalo
                    ? "Tu sesión expiró o el token no es válido. Vuelve a iniciar sesión."
                    : "Debes iniciar sesión para acceder a este recurso.");
        };
    }

    public AccessDeniedHandler sinPermiso() {
        return (request, response, excepcion) ->
                escribir(response, 403, "No tienes permiso para realizar esta acción.");
    }

    private void escribir(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), new ErrorResponse(estado, mensaje));
    }
}
