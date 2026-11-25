package cl.mercurystore.backend.controller;

import cl.mercurystore.backend.config.DatosIniciales;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Administración")
public class AdminController {

    private final DatosIniciales datos;

    public AdminController(DatosIniciales datos) {
        this.datos = datos;
    }

    @PostMapping("/reiniciar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('Administrador')")
    @Operation(summary = "Restablece los datos de ejemplo", description = "Útil antes de una demo. Borra órdenes, productos y usuarios creados.")
    public void reiniciar() {
        datos.reiniciar();
    }
}
