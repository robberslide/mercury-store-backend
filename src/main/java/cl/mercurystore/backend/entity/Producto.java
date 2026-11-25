package cl.mercurystore.backend.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Producto del catálogo. En una tienda digital el stock son los códigos disponibles. */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(name = "stock_critico")
    private Integer stockCritico;

    @Column(nullable = false, length = 40)
    private String categoria;

    @Column(length = 200)
    private String imagen;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_imagenes", joinColumns = @JoinColumn(name = "producto_codigo"))
    @OrderColumn(name = "posicion")
    @Column(name = "url", length = 200)
    private List<String> imagenes = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_fotos", joinColumns = @JoinColumn(name = "producto_codigo"))
    @OrderColumn(name = "posicion")
    @Column(name = "url", length = 200)
    private List<String> fotos = new ArrayList<>();

    public Producto() {
    }

    public Producto(String codigo, String nombre, String descripcion, Integer precio, Integer stock,
                    Integer stockCritico, String categoria, String imagen, List<String> imagenes, List<String> fotos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.stockCritico = stockCritico;
        this.categoria = categoria;
        this.imagen = imagen;
        this.imagenes = new ArrayList<>(imagenes);
        this.fotos = new ArrayList<>(fotos);
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStockCritico() { return stockCritico; }
    public void setStockCritico(Integer stockCritico) { this.stockCritico = stockCritico; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public List<String> getImagenes() { return imagenes; }
    public void setImagenes(List<String> imagenes) { this.imagenes = imagenes; }
    public List<String> getFotos() { return fotos; }
    public void setFotos(List<String> fotos) { this.fotos = fotos; }
}
