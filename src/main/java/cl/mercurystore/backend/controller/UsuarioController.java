package cl.mercurystore.backend.controller;

import cl.mercurystore.backend.dto.UsuarioDTO;
import cl.mercurystore.backend.dto.UsuarioRequest;
import cl.mercurystore.backend.security.UsuarioSesion;
import cl.mercurystore.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios (solo Administrador)")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/existe-correo")
    @Operation(summary = "Indica si un correo ya está registrado", description = "Público: lo usa el formulario de registro.")
    public Map<String, Boolean> existeCorreo(@RequestParam String correo, @RequestParam(required = false) String ignorarRun) {
        return Map.of("existe", servicio.existeCorreo(correo, ignorarRun));
    }

    @GetMapping
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Lista los usuarios")
    public List<UsuarioDTO> listar() {
        return servicio.listar();
    }

    @GetMapping("/{run}")
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Busca un usuario por RUN")
    public UsuarioDTO buscar(@PathVariable String run) {
        return servicio.buscar(run);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crea un usuario con cualquier rol")
    public UsuarioDTO crear(@Valid @RequestBody UsuarioRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{run}")
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualiza un usuario", description = "Si la contraseña viene vacía se mantiene la actual.")
    public UsuarioDTO actualizar(@PathVariable String run, @Valid @RequestBody UsuarioRequest datos,
                                 @AuthenticationPrincipal UsuarioSesion sesion) {
        return servicio.actualizar(run, datos, sesion.run());
    }

    @DeleteMapping("/{run}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Elimina un usuario", description = "Sus órdenes se conservan como historial.")
    public void eliminar(@PathVariable String run, @AuthenticationPrincipal UsuarioSesion sesion) {
        servicio.eliminar(run, sesion.run());
    }
}
