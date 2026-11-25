package cl.mercurystore.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Orden de compra. Los totales los calcula el backend, no el navegador. */
@Entity
@Table(name = "ordenes")
public class Orden {

    @Id
    @Column(length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoOrden estado = EstadoOrden.Pendiente;

    @Column(nullable = false, length = 150)
    private String cliente;

    @Column(length = 100)
    private String correo;

    @Column(name = "usuario_juego", length = 50)
    private String usuarioJuego;

    @Column(length = 20)
    private String telefono;

    @Column(length = 60)
    private String metodo;

    @Column(length = 30)
    private String comprobante;

    private Integer subtotal;
    private Integer descuento;

    @Column(length = 20)
    private String cupon;

    @Column(nullable = false)
    private Integer total;

    /** Cliente que hizo la compra (las órdenes de ejemplo no tienen). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_run")
    private Usuario usuario;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<DetalleOrden> items = new ArrayList<>();

    public Orden() {
    }

    public void agregarItem(DetalleOrden item) {
        item.setOrden(this);
        items.add(item);
    }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getUsuarioJuego() { return usuarioJuego; }
    public void setUsuarioJuego(String usuarioJuego) { this.usuarioJuego = usuarioJuego; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }
    public String getComprobante() { return comprobante; }
    public void setComprobante(String comprobante) { this.comprobante = comprobante; }
    public Integer getSubtotal() { return subtotal; }
    public void setSubtotal(Integer subtotal) { this.subtotal = subtotal; }
    public Integer getDescuento() { return descuento; }
    public void setDescuento(Integer descuento) { this.descuento = descuento; }
    public String getCupon() { return cupon; }
    public void setCupon(String cupon) { this.cupon = cupon; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<DetalleOrden> getItems() { return items; }
    public void setItems(List<DetalleOrden> items) { this.items = items; }
}
