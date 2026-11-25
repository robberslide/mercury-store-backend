package cl.mercurystore.backend.controller;

import cl.mercurystore.backend.dto.*;
import cl.mercurystore.backend.security.UsuarioSesion;
import cl.mercurystore.backend.service.AuthService;
import cl.mercurystore.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Login, registro y renovación de tokens JWT")
public class AuthController {

    private final AuthService auth;
    private final UsuarioService usuarios;

    public AuthController(AuthService auth, UsuarioService usuarios) {
        this.auth = auth;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión", description = "Devuelve un token de acceso (30 min) y uno de renovación (7 días).")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return auth.login(datos.correo(), datos.password());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el token", description = "Cambia un token de renovación válido por un par nuevo.")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest datos) {
        return auth.renovar(datos.refreshToken());
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una cuenta de cliente", description = "El registro público siempre crea usuarios con rol Cliente.")
    public UsuarioDTO registrar(@Valid @RequestBody UsuarioRequest datos) {
        return usuarios.registrarCliente(datos);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Usuario de la sesión actual", description = "El frontend lo usa al recargar la página para recuperar la sesión.")
    public UsuarioDTO yo(@AuthenticationPrincipal UsuarioSesion sesion) {
        return usuarios.buscar(sesion.run());
    }
}
