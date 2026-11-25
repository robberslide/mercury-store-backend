package cl.mercurystore.backend.repository;

import cl.mercurystore.backend.entity.EstadoOrden;
import cl.mercurystore.backend.entity.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, String> {
    List<Orden> findAllByOrderByFechaDescNumeroDesc();
    List<Orden> findByEstadoOrderByFechaDescNumeroDesc(EstadoOrden estado);
    List<Orden> findByUsuarioRunOrderByFechaDescNumeroDesc(String run);

    /** Mayor correlativo usado en los números "OC-XXXX". */
    @Query("select o.numero from Orden o")
    List<String> todosLosNumeros();
}
