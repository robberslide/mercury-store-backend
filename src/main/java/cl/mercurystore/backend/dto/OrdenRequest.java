package cl.mercurystore.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

/** Datos del checkout. */
public record OrdenRequest(
        @NotEmpty(message = "El carro está vacío.") List<@Valid ItemOrdenRequest> items,
        String cupon,
        @NotBlank(message = "El correo es obligatorio.") @Email(message = "El correo no tiene un formato válido.") String correo,
        @NotBlank(message = "El usuario o ID de jugador es obligatorio.") @Size(max = 50) String usuarioJuego,
        @Pattern(regexp = "^$|^9\\d{8}$", message = "Escribe un celular de 9 dígitos que empiece con 9.") String telefono,
        @NotBlank(message = "El método de pago es obligatorio.") @Size(max = 60) String metodo,
        @Size(max = 30) String comprobante
) {
}
