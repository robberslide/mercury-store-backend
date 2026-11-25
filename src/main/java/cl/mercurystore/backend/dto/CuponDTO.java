package cl.mercurystore.backend.dto;

import cl.mercurystore.backend.entity.Cupon;

public record CuponDTO(String codigo, Integer descuento, String detalle) {
    public static CuponDTO desde(Cupon c) {
        return new CuponDTO(c.getCodigo(), c.getDescuento(), c.getDetalle());
    }
}
