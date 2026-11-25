package cl.mercurystore.backend.dto;

import cl.mercurystore.backend.entity.Producto;
import jakarta.validation.constraints.*;

import java.util.List;

/** Datos de un producto que viajan entre el frontend y la API. */
public record ProductoDTO(
        @NotBlank(message = "El código es obligatorio.")
        @Size(max = 20, message = "El código admite hasta 20 caracteres.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres.")
        String nombre,

        @Size(max = 500, message = "La descripción admite hasta 500 caracteres.")
        String descripcion,

        @NotNull(message = "El precio es obligatorio.")
        @Min(value = 0, message = "El precio no puede ser negativo.")
        Integer precio,

        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Min(value = 0, message = "El stock crítico no puede ser negativo.")
        Integer stockCritico,

        @NotBlank(message = "La categoría es obligatoria.")
        String categoria,

        String imagen,
        List<String> imagenes,
        List<String> fotos
) {
    public static ProductoDTO desde(Producto p) {
        return new ProductoDTO(p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getStock(),
                p.getStockCritico(), p.getCategoria(), p.getImagen(),
                List.copyOf(p.getImagenes()), List.copyOf(p.getFotos()));
    }
}
