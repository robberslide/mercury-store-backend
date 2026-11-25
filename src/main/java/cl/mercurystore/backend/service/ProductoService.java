package cl.mercurystore.backend.service;

import cl.mercurystore.backend.dto.ProductoDTO;
import cl.mercurystore.backend.entity.Producto;
import cl.mercurystore.backend.exception.RecursoNoEncontradoException;
import cl.mercurystore.backend.exception.ReglaNegocioException;
import cl.mercurystore.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Lógica de negocio del catálogo. */
@Service
public class ProductoService {

    public static final Set<String> CATEGORIAS = Set.of("Recargas", "Gift cards", "Juegos PC", "Cuentas", "Merch");
    private static final String IMAGEN_POR_DEFECTO = "/img/producto-10.svg";

    private final ProductoRepository productos;

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> listar(String categoria) {
        List<Producto> lista = (categoria == null || categoria.isBlank())
                ? productos.findAllByOrderByCodigoAsc()
                : productos.findByCategoriaOrderByCodigoAsc(categoria);
        return lista.stream().map(ProductoDTO::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDTO buscar(String codigo) {
        return ProductoDTO.desde(obtener(codigo));
    }

    @Transactional
    public ProductoDTO crear(ProductoDTO datos) {
        String codigo = normalizarCodigo(datos.codigo());
        if (productos.existsById(codigo)) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + codigo + ".", true);
        }
        validarCategoria(datos.categoria());

        Producto p = new Producto();
        p.setCodigo(codigo);
        copiar(datos, p);
        if (p.getImagen() == null || p.getImagen().isBlank()) p.setImagen(IMAGEN_POR_DEFECTO);
        return ProductoDTO.desde(productos.save(p));
    }

    @Transactional
    public ProductoDTO actualizar(String codigo, ProductoDTO datos) {
        Producto p = obtener(codigo);
        validarCategoria(datos.categoria());
        copiar(datos, p);
        return ProductoDTO.desde(productos.save(p));
    }

    @Transactional
    public void eliminar(String codigo) {
        productos.delete(obtener(codigo));
    }

    Producto obtener(String codigo) {
        return productos.findById(normalizarCodigo(codigo))
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto " + codigo + "."));
    }

    private void copiar(ProductoDTO d, Producto p) {
        p.setNombre(d.nombre().trim());
        p.setDescripcion(d.descripcion() == null ? "" : d.descripcion().trim());
        p.setPrecio(d.precio());
        p.setStock(d.stock());
        p.setStockCritico(d.stockCritico() == null ? 0 : d.stockCritico());
        p.setCategoria(d.categoria());
        if (d.imagen() != null && !d.imagen().isBlank()) p.setImagen(d.imagen());
        if (d.imagenes() != null) p.setImagenes(new java.util.ArrayList<>(d.imagenes()));
        if (d.fotos() != null) p.setFotos(new java.util.ArrayList<>(d.fotos()));
    }

    private void validarCategoria(String categoria) {
        if (!CATEGORIAS.contains(categoria)) {
            throw new ReglaNegocioException("La categoría \"" + categoria + "\" no existe.");
        }
    }

    private static String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }
}
