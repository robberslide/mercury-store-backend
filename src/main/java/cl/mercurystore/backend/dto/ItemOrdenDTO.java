package cl.mercurystore.backend.dto;

import cl.mercurystore.backend.entity.DetalleOrden;

public record ItemOrdenDTO(String codigo, String nombre, Integer cantidad, Integer precio) {
    public static ItemOrdenDTO desde(DetalleOrden d) {
        return new ItemOrdenDTO(d.getCodigo(), d.getNombre(), d.getCantidad(), d.getPrecio());
    }
}
