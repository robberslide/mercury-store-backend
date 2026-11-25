package cl.mercurystore.backend.security;

import cl.mercurystore.backend.entity.Rol;
import cl.mercurystore.backend.entity.Usuario;

/** Usuario autenticado de la petición actual (sale del JWT y se confirma contra la BD). */
public record UsuarioSesion(String run, String nombre, String apellidos, String correo, Rol rol) {

    public static UsuarioSesion desde(Usuario u) {
        return new UsuarioSesion(u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getTipo());
    }

    public boolean esPersonal() {
        return rol == Rol.Administrador || rol == Rol.Vendedor;
    }

    public String nombreCompleto() {
        return nombre + " " + apellidos;
    }
}
