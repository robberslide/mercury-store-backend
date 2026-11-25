package cl.mercurystore.backend.dto;

import cl.mercurystore.backend.validation.RunValido;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Datos para crear o editar un usuario.
 * La contraseña es obligatoria al crear; al editar, si viene vacía se mantiene la actual.
 */
public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio.")
        @RunValido
        String run,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 50, message = "El nombre admite hasta 50 caracteres.")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(max = 100, message = "Los apellidos admiten hasta 100 caracteres.")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato válido.")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres.")
        String correo,

        @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
        LocalDate fechaNacimiento,

        String tipo,

        @NotBlank(message = "La región es obligatoria.")
        String region,

        @NotBlank(message = "La comuna es obligatoria.")
        String comuna,

        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 300, message = "La dirección admite hasta 300 caracteres.")
        String direccion,

        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres.")
        String password
) {
}
