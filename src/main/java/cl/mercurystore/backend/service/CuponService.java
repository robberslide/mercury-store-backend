package cl.mercurystore.backend.service;

import cl.mercurystore.backend.dto.CuponDTO;
import cl.mercurystore.backend.entity.Cupon;
import cl.mercurystore.backend.exception.RecursoNoEncontradoException;
import cl.mercurystore.backend.repository.CuponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CuponService {

    private final CuponRepository cupones;

    public CuponService(CuponRepository cupones) {
        this.cupones = cupones;
    }

    @Transactional(readOnly = true)
    public CuponDTO validar(String codigo) {
        return buscarActivo(codigo).map(CuponDTO::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ese cupón no existe o ya venció."));
    }

    Optional<Cupon> buscarActivo(String codigo) {
        if (codigo == null || codigo.isBlank()) return Optional.empty();
        return cupones.findById(codigo.trim().toUpperCase()).filter(Cupon::isActivo);
    }
}
