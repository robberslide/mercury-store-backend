package cl.mercurystore.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Lo único que el navegador manda de cada línea: código y cantidad. El precio lo pone el backend. */
public record ItemOrdenRequest(
        @NotBlank(message = "Falta el código del producto.") String codigo,
        @NotNull(message = "Falta la cantidad.") @Min(value = 1, message = "La cantidad mínima es 1.") Integer cantidad
) {
}
