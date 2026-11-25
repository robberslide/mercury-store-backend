package cl.mercurystore.backend.exception;

/** 400/409: la petición rompe una regla del negocio (stock, duplicados, etc.). */
public class ReglaNegocioException extends RuntimeException {
    private final boolean conflicto;

    public ReglaNegocioException(String mensaje) {
        this(mensaje, false);
    }

    public ReglaNegocioException(String mensaje, boolean conflicto) {
        super(mensaje);
        this.conflicto = conflicto;
    }

    public boolean esConflicto() {
        return conflicto;
    }
}
