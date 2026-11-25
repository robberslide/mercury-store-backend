package cl.mercurystore.backend.repository;

import cl.mercurystore.backend.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    List<Producto> findByCategoriaOrderByCodigoAsc(String categoria);
    List<Producto> findAllByOrderByCodigoAsc();
}
