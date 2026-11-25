package cl.mercurystore.backend.controller;

import cl.mercurystore.backend.dto.ProductoDTO;
import cl.mercurystore.backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catálogo: lectura pública, gestión solo Administrador")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Lista los productos", description = "Filtro opcional por categoría.")
    public List<ProductoDTO> listar(@RequestParam(required = false) String categoria) {
        return servicio.listar(categoria);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Busca un producto por código")
    public ProductoDTO buscar(@PathVariable String codigo) {
        return servicio.buscar(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crea un producto (Administrador)")
    public ProductoDTO crear(@Valid @RequestBody ProductoDTO datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{codigo}")
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualiza un producto (Administrador)")
    public ProductoDTO actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoDTO datos) {
        return servicio.actualizar(codigo, datos);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('Administrador')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Elimina un producto (Administrador)")
    public void eliminar(@PathVariable String codigo) {
        servicio.eliminar(codigo);
    }
}
