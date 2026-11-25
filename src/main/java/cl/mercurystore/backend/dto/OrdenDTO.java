package cl.mercurystore.backend.dto;

import cl.mercurystore.backend.entity.Orden;

import java.time.LocalDate;
import java.util.List;

public record OrdenDTO(
        String numero,
        LocalDate fecha,
        String estado,
        String cliente,
        String correo,
        String usuarioJuego,
        String telefono,
        String metodo,
        String comprobante,
        Integer subtotal,
        Integer descuento,
        String cupon,
        Integer total,
        List<ItemOrdenDTO> items
) {
    public static OrdenDTO desde(Orden o) {
        return new OrdenDTO(o.getNumero(), o.getFecha(), o.getEstado().name(), o.getCliente(), o.getCorreo(),
                o.getUsuarioJuego(), o.getTelefono(), o.getMetodo(), o.getComprobante(), o.getSubtotal(),
                o.getDescuento(), o.getCupon(), o.getTotal(),
                o.getItems().stream().map(ItemOrdenDTO::desde).toList());
    }
}
