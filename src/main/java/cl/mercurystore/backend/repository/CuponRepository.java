package cl.mercurystore.backend.repository;

import cl.mercurystore.backend.entity.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuponRepository extends JpaRepository<Cupon, String> {
}
