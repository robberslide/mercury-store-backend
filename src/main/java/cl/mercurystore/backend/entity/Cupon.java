package cl.mercurystore.backend.entity;

import jakarta.persistence.*;

/** Cupón de descuento porcentual sobre el subtotal. */
@Entity
@Table(name = "cupones")
public class Cupon {

    @Id
    @Column(length = 20)
    private String codigo;

    @Column(nullable = false)
    private Integer descuento;

    @Column(length = 100)
    private String detalle;

    @Column(nullable = false)
    private boolean activo = true;

    public Cupon() {
    }

    public Cupon(String codigo, Integer descuento, String detalle) {
        this.codigo = codigo;
        this.descuento = descuento;
        this.detalle = detalle;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Integer getDescuento() { return descuento; }
    public void setDescuento(Integer descuento) { this.descuento = descuento; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
