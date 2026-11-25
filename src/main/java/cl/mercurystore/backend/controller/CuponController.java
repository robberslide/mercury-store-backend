package cl.mercurystore.backend.controller;

import cl.mercurystore.backend.dto.CuponDTO;
import cl.mercurystore.backend.service.CuponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cupones")
@Tag(name = "Cupones")
public class CuponController {

    private final CuponService servicio;

    public CuponController(CuponService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Valida un cupón", description = "Devuelve el porcentaje de descuento o 404 si no existe.")
    public CuponDTO validar(@PathVariable String codigo) {
        return servicio.validar(codigo);
    }
}
