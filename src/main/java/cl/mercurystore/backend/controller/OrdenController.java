package cl.mercurystore.backend.controller;

import cl.mercurystore.backend.dto.EstadoRequest;
import cl.mercurystore.backend.dto.OrdenDTO;
import cl.mercurystore.backend.dto.OrdenRequest;
import cl.mercurystore.backend.security.UsuarioSesion;
import cl.mercurystore.backend.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Órdenes", description = "Compras: el cliente crea y ve las suyas; el personal las gestiona")
public class OrdenController {

    private final OrdenService servicio;

    public OrdenController(OrdenService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Administrador','Vendedor')")
    @Operation(summary = "Lista todas las órdenes (Administrador y Vendedor)", description = "Filtro opcional: Pendiente, Entregado o Anulado.")
    public List<OrdenDTO> listar(@RequestParam(required = false) String estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/mias")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Órdenes del usuario conectado")
    public List<OrdenDTO> mias(@AuthenticationPrincipal UsuarioSesion sesion) {
        return servicio.mias(sesion);
    }

    @GetMapping("/{numero}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Detalle de una orden", description = "El personal ve todas; un cliente solo las suyas.")
    public OrdenDTO buscar(@PathVariable String numero, @AuthenticationPrincipal UsuarioSesion sesion) {
        return servicio.buscar(numero, sesion);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Crea una orden (checkout)", description = "Valida stock, aplica el cupón, calcula totales y descuenta inventario.")
    public OrdenDTO crear(@Valid @RequestBody OrdenRequest datos, @AuthenticationPrincipal UsuarioSesion sesion) {
        return servicio.crear(datos, sesion);
    }

    @PatchMapping("/{numero}/estado")
    @PreAuthorize("hasAnyRole('Administrador','Vendedor')")
    @Operation(summary = "Cambia el estado de una orden", description = "Al anular una orden pendiente el stock vuelve al inventario.")
    public OrdenDTO cambiarEstado(@PathVariable String numero, @Valid @RequestBody EstadoRequest datos) {
        return servicio.cambiarEstado(numero, datos.estado());
    }
}
