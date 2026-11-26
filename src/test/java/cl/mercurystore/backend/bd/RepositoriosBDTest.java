package cl.mercurystore.backend.bd;

import cl.mercurystore.backend.entity.*;
import cl.mercurystore.backend.repository.CuponRepository;
import cl.mercurystore.backend.repository.OrdenRepository;
import cl.mercurystore.backend.repository.ProductoRepository;
import cl.mercurystore.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas de la capa de base de datos (entidades + repositorios JPA).
 * @DataJpaTest levanta solo JPA con una BD H2 en memoria vacía; cada prueba
 * corre en una transacción que se deshace al final, así no se afectan entre sí.
 * flush() obliga a escribir en la BD y clear() vacía la caché de Hibernate,
 * para que la lectura siguiente venga realmente de la base de datos.
 */
@DataJpaTest
@DisplayName("Base de datos: entidades y repositorios")
class RepositoriosBDTest {

    @Autowired private TestEntityManager em;
    @Autowired private ProductoRepository productos;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private OrdenRepository ordenes;
    @Autowired private CuponRepository cupones;

    // ---------- Ayudas ----------
    private Producto producto(String codigo, String categoria, int stock) {
        return new Producto(codigo, "Producto " + codigo, "Descripción", 1000, stock, 2, categoria,
                "/img/a.svg", List.of("/img/a.svg", "/img/b.svg", "/img/c.svg"), List.of("/img/foto.jpg"));
    }

    private Usuario usuario(String run, String correo, Rol rol) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre("Nombre");
        u.setApellidos("Apellido");
        u.setCorreo(correo);
        u.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        u.setTipo(rol);
        u.setRegion("Región Metropolitana de Santiago");
        u.setComuna("Santiago");
        u.setDireccion("Calle 1");
        u.setPasswordHash("$2a$10$hashDePrueba");
        return u;
    }

    private Orden orden(String numero, EstadoOrden estado, Usuario usuario, DetalleOrden... items) {
        Orden o = new Orden();
        o.setNumero(numero);
        o.setFecha(LocalDate.of(2026, 11, 26));
        o.setEstado(estado);
        o.setCliente("Cliente");
        o.setUsuario(usuario);
        int total = 0;
        for (DetalleOrden d : items) {
            o.agregarItem(d);
            total += d.getPrecio() * d.getCantidad();
        }
        o.setSubtotal(total);
        o.setDescuento(0);
        o.setTotal(total);
        return o;
    }

    private long contar(String tabla) {
        return ((Number) em.getEntityManager().createNativeQuery("select count(*) from " + tabla).getSingleResult()).longValue();
    }

    // ---------- Productos ----------
    @Test
    @DisplayName("Un producto se guarda y se lee desde la BD con sus listas de imágenes en orden")
    void guardaYLeeProducto() {
        productos.save(producto("TST-001", "Recargas", 10));
        em.flush();
        em.clear();

        Producto leido = productos.findById("TST-001").orElseThrow();
        assertThat(leido.getNombre()).isEqualTo("Producto TST-001");
        assertThat(leido.getPrecio()).isEqualTo(1000);
        assertThat(leido.getImagenes()).containsExactly("/img/a.svg", "/img/b.svg", "/img/c.svg");
        assertThat(leido.getFotos()).containsExactly("/img/foto.jpg");
        assertThat(contar("producto_imagenes")).isEqualTo(3);
    }

    @Test
    @DisplayName("Actualizar y eliminar un producto se refleja en la BD (y se borran sus imágenes)")
    void actualizaYEliminaProducto() {
        productos.save(producto("TST-002", "Recargas", 10));
        em.flush();
        em.clear();

        Producto p = productos.findById("TST-002").orElseThrow();
        p.setStock(3);
        productos.save(p);
        em.flush();
        em.clear();
        assertThat(productos.findById("TST-002").orElseThrow().getStock()).isEqualTo(3);

        productos.deleteById("TST-002");
        em.flush();
        assertThat(productos.existsById("TST-002")).isFalse();
        assertThat(contar("producto_imagenes")).isZero();
    }

    @Test
    @DisplayName("Consulta por categoría devuelve solo esa categoría, ordenada por código")
    void consultaPorCategoria() {
        productos.saveAll(List.of(producto("REC-002", "Recargas", 1), producto("GFT-001", "Gift cards", 1),
                producto("REC-001", "Recargas", 1)));
        em.flush();

        assertThat(productos.findByCategoriaOrderByCodigoAsc("Recargas"))
                .extracting(Producto::getCodigo).containsExactly("REC-001", "REC-002");
        assertThat(productos.findAllByOrderByCodigoAsc())
                .extracting(Producto::getCodigo).containsExactly("GFT-001", "REC-001", "REC-002");
    }

    // ---------- Usuarios ----------
    @Test
    @DisplayName("El correo es único en la BD: un segundo usuario con el mismo correo se rechaza")
    void correoUnico() {
        usuarios.saveAndFlush(usuario("111111111", "repetido@duoc.cl", Rol.Cliente));
        assertThatThrownBy(() -> usuarios.saveAndFlush(usuario("222222222", "repetido@duoc.cl", Rol.Cliente)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Búsqueda de correo sin distinguir mayúsculas y excluyendo un RUN")
    void buscaCorreo() {
        usuarios.saveAndFlush(usuario("111111111", "ana@duoc.cl", Rol.Cliente));

        assertThat(usuarios.findByCorreoIgnoreCase("ANA@DUOC.CL")).isPresent();
        assertThat(usuarios.existsByCorreoIgnoreCase("Ana@Duoc.cl")).isTrue();
        assertThat(usuarios.existsByCorreoIgnoreCaseAndRunNot("ana@duoc.cl", "111111111")).isFalse();
        assertThat(usuarios.existsByCorreoIgnoreCaseAndRunNot("ana@duoc.cl", "999999999")).isTrue();
    }

    @Test
    @DisplayName("El rol se guarda como texto legible ('Administrador'), no como número")
    void rolComoTexto() {
        usuarios.saveAndFlush(usuario("111111111", "admin@duoc.cl", Rol.Administrador));
        Object tipo = em.getEntityManager()
                .createNativeQuery("select tipo from usuarios where run = '111111111'").getSingleResult();
        assertThat(tipo).isEqualTo("Administrador");
    }

    @Test
    @DisplayName("Campos obligatorios: un usuario sin contraseña no se puede guardar")
    void camposObligatorios() {
        Usuario sinClave = usuario("111111111", "x@duoc.cl", Rol.Cliente);
        sinClave.setPasswordHash(null);
        assertThatThrownBy(() -> usuarios.saveAndFlush(sinClave)).isInstanceOf(DataIntegrityViolationException.class);
    }

    // ---------- Órdenes ----------
    @Test
    @DisplayName("Una orden se guarda junto con su detalle (cascada) y se lee completa")
    void ordenConDetalle() {
        Usuario cliente = usuarios.saveAndFlush(usuario("111111111", "c@duoc.cl", Rol.Cliente));
        ordenes.save(orden("OC-2001", EstadoOrden.Pendiente, cliente,
                new DetalleOrden("REC-001", "Monedas", 2, 1000),
                new DetalleOrden("GFT-001", "Gift card", 1, 5000)));
        em.flush();
        em.clear();

        Orden leida = ordenes.findById("OC-2001").orElseThrow();
        assertThat(leida.getItems()).hasSize(2);
        assertThat(leida.getItems()).extracting(DetalleOrden::getCodigo).containsExactly("REC-001", "GFT-001");
        assertThat(leida.getTotal()).isEqualTo(7000);
        assertThat(leida.getUsuario().getRun()).isEqualTo("111111111");
        assertThat(contar("detalle_orden")).isEqualTo(2);
    }

    @Test
    @DisplayName("Al eliminar una orden se elimina su detalle (no quedan filas huérfanas)")
    void eliminarOrdenBorraDetalle() {
        ordenes.save(orden("OC-2002", EstadoOrden.Pendiente, null, new DetalleOrden("REC-001", "Monedas", 1, 1000)));
        em.flush();
        assertThat(contar("detalle_orden")).isEqualTo(1);

        ordenes.deleteById("OC-2002");
        em.flush();
        assertThat(contar("detalle_orden")).isZero();
    }

    @Test
    @DisplayName("Consultas de órdenes: por estado, por usuario y lista de números")
    void consultasOrdenes() {
        Usuario cliente = usuarios.saveAndFlush(usuario("111111111", "c@duoc.cl", Rol.Cliente));
        ordenes.saveAll(List.of(
                orden("OC-3001", EstadoOrden.Pendiente, cliente, new DetalleOrden("A", "A", 1, 1)),
                orden("OC-3002", EstadoOrden.Entregado, null, new DetalleOrden("B", "B", 1, 1)),
                orden("OC-3003", EstadoOrden.Pendiente, null, new DetalleOrden("C", "C", 1, 1))));
        em.flush();

        assertThat(ordenes.findByEstadoOrderByFechaDescNumeroDesc(EstadoOrden.Pendiente))
                .extracting(Orden::getNumero).containsExactly("OC-3003", "OC-3001");
        assertThat(ordenes.findByUsuarioRunOrderByFechaDescNumeroDesc("111111111"))
                .extracting(Orden::getNumero).containsExactly("OC-3001");
        assertThat(ordenes.todosLosNumeros()).containsExactlyInAnyOrder("OC-3001", "OC-3002", "OC-3003");
    }

    @Test
    @DisplayName("Integridad referencial: no se puede borrar un usuario que tiene órdenes asociadas")
    void llaveForanea() {
        Usuario cliente = usuarios.saveAndFlush(usuario("111111111", "c@duoc.cl", Rol.Cliente));
        ordenes.saveAndFlush(orden("OC-4001", EstadoOrden.Pendiente, cliente, new DetalleOrden("A", "A", 1, 1)));

        usuarios.delete(cliente);
        assertThatThrownBy(() -> em.flush()).isInstanceOf(jakarta.persistence.PersistenceException.class);
    }

    // ---------- Cupones ----------
    @Test
    @DisplayName("Los cupones se guardan activos por defecto")
    void cupones() {
        cupones.saveAndFlush(new Cupon("PRUEBA15", 15, "15%"));
        em.clear();
        Cupon c = cupones.findById("PRUEBA15").orElseThrow();
        assertThat(c.getDescuento()).isEqualTo(15);
        assertThat(c.isActivo()).isTrue();
    }
}
