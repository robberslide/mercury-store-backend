package cl.mercurystore.backend.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error de la API: el frontend siempre lee "mensaje". */
public record ErrorResponse(int estado, String mensaje, Map<String, String> errores, LocalDateTime fecha) {
    public ErrorResponse(int estado, String mensaje) {
        this(estado, mensaje, Map.of(), LocalDateTime.now());
    }

    public ErrorResponse(int estado, String mensaje, Map<String, String> errores) {
        this(estado, mensaje, errores, LocalDateTime.now());
    }
}
