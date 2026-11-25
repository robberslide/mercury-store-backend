package cl.mercurystore.backend.service;

import cl.mercurystore.backend.dto.UsuarioDTO;
import cl.mercurystore.backend.dto.UsuarioRequest;
import cl.mercurystore.backend.entity.Rol;
import cl.mercurystore.backend.entity.Usuario;
import cl.mercurystore.backend.exception.RecursoNoEncontradoException;
import cl.mercurystore.backend.exception.ReglaNegocioException;
import cl.mercurystore.backend.repository.OrdenRepository;
import cl.mercurystore.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lógica de negocio de usuarios. Las contraseñas se cifran con BCrypt antes de guardarse. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final OrdenRepository ordenes;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, OrdenRepository ordenes, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.ordenes = ordenes;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar() {
        return usuarios.findAll().stream().map(UsuarioDTO::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscar(String run) {
        return UsuarioDTO.desde(obtener(run));
    }

    @Transactional(readOnly = true)
    public boolean existeCorreo(String correo, String runIgnorado) {
        String limpio = correo == null ? "" : correo.trim();
        return runIgnorado == null || runIgnorado.isBlank()
                ? usuarios.existsByCorreoIgnoreCase(limpio)
                : usuarios.existsByCorreoIgnoreCaseAndRunNot(limpio, runIgnorado.trim().toUpperCase());
    }

    /** Registro público: siempre crea un Cliente, sin importar el tipo que llegue. */
    @Transactional
    public UsuarioDTO registrarCliente(UsuarioRequest datos) {
        return crear(datos, Rol.Cliente);
    }

    /** Creación desde el panel: el Administrador elige el rol. */
    @Transactional
    public UsuarioDTO crear(UsuarioRequest datos) {
        return crear(datos, convertirRol(datos.tipo()));
    }

    private UsuarioDTO crear(UsuarioRequest datos, Rol rol) {
        String run = datos.run().trim().toUpperCase();
        if (usuarios.existsById(run)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese RUN.", true);
        }
        if (usuarios.existsByCorreoIgnoreCase(datos.correo().trim())) {
            throw new ReglaNegocioException("Ya hay una cuenta con ese correo.", true);
        }
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria.");
        }

        Usuario u = new Usuario();
        u.setRun(run);
        copiar(datos, u);
        u.setTipo(rol);
        u.setPasswordHash(encoder.encode(datos.password()));
        return UsuarioDTO.desde(usuarios.save(u));
    }

    @Transactional
    public UsuarioDTO actualizar(String run, UsuarioRequest datos, String runSesion) {
        Usuario u = obtener(run);
        if (usuarios.existsByCorreoIgnoreCaseAndRunNot(datos.correo().trim(), u.getRun())) {
            throw new ReglaNegocioException("Ya hay una cuenta con ese correo.", true);
        }
        Rol nuevoRol = convertirRol(datos.tipo());
        if (u.getRun().equals(runSesion) && nuevoRol != Rol.Administrador) {
            throw new ReglaNegocioException("No puedes quitarte a ti mismo el rol de Administrador.");
        }
        copiar(datos, u);
        u.setTipo(nuevoRol);
        // Al editar, la contraseña es opcional: vacía = se mantiene la actual
        if (datos.password() != null && !datos.password().isBlank()) {
            u.setPasswordHash(encoder.encode(datos.password()));
        }
        return UsuarioDTO.desde(usuarios.save(u));
    }

    @Transactional
    public void eliminar(String run, String runSesion) {
        Usuario u = obtener(run);
        if (u.getRun().equals(runSesion)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta mientras la usas.");
        }
        // Las órdenes se conservan como historial de ventas, sin el vínculo al usuario
        ordenes.findByUsuarioRunOrderByFechaDescNumeroDesc(u.getRun()).forEach(o -> o.setUsuario(null));
        usuarios.delete(u);
    }

    Usuario obtener(String run) {
        String limpio = run == null ? "" : run.trim().toUpperCase();
        return usuarios.findById(limpio)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con RUN " + run + "."));
    }

    private void copiar(UsuarioRequest d, Usuario u) {
        u.setNombre(d.nombre().trim());
        u.setApellidos(d.apellidos().trim());
        u.setCorreo(d.correo().trim().toLowerCase());
        u.setFechaNacimiento(d.fechaNacimiento());
        u.setRegion(d.region());
        u.setComuna(d.comuna());
        u.setDireccion(d.direccion().trim());
    }

    private static Rol convertirRol(String tipo) {
        if (tipo == null || tipo.isBlank()) return Rol.Cliente;
        try {
            return Rol.valueOf(tipo.trim());
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("El tipo de usuario \"" + tipo + "\" no existe.");
        }
    }
}
