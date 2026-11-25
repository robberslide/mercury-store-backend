package cl.mercurystore.backend.dto;

import cl.mercurystore.backend.entity.Usuario;

import java.time.LocalDate;

/** Usuario tal como lo ve el frontend: nunca incluye la contraseña. */
public record UsuarioDTO(
        String run,
        String nombre,
        String apellidos,
        String correo,
        LocalDate fechaNacimiento,
        String tipo,
        String region,
        String comuna,
        String direccion
) {
    public static UsuarioDTO desde(Usuario u) {
        return new UsuarioDTO(u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getFechaNacimiento(),
                u.getTipo().name(), u.getRegion(), u.getComuna(), u.getDireccion());
    }
}
