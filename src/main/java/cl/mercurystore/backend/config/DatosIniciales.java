package cl.mercurystore.backend.config;

import cl.mercurystore.backend.entity.*;
import cl.mercurystore.backend.repository.CuponRepository;
import cl.mercurystore.backend.repository.OrdenRepository;
import cl.mercurystore.backend.repository.ProductoRepository;
import cl.mercurystore.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Carga los datos de la tienda la primera vez que arranca (BD vacía).
 * Son los mismos productos, usuarios, órdenes y cupones de las entregas 1 y 2.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final OrdenRepository ordenes;
    private final CuponRepository cupones;
    private final PasswordEncoder encoder;

    public DatosIniciales(ProductoRepository productos, UsuarioRepository usuarios, OrdenRepository ordenes,
                          CuponRepository cupones, PasswordEncoder encoder) {
        this.productos = productos;
        this.usuarios = usuarios;
        this.ordenes = ordenes;
        this.cupones = cupones;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (productos.count() == 0) cargar();
    }

    /** Borra todo y vuelve a cargar los datos de ejemplo (botón "Restablecer datos" del panel). */
    @Transactional
    public void reiniciar() {
        ordenes.deleteAll();
        productos.deleteAll();
        usuarios.deleteAll();
        cupones.deleteAll();
        ordenes.flush();
        cargar();
    }

    private void cargar() {
        productos.saveAll(List.of(
                producto("REC-001", "1.000 monedas Fortnite", "Recarga de 1.000 monedas para tu cuenta. Se entrega mediante código canjeable dentro de los 30 minutos siguientes al pago, en horario de atención.", 8990, 24, 6, "Recargas", 1, "rec-001-1.jpg"),
                producto("REC-002", "2.800 monedas Fortnite", "El pack más pedido. Rinde bastante más por peso que el de 1.000 y alcanza para el pase de temporada completo.", 22990, 12, 4, "Recargas", 2, "rec-002-1.jpg"),
                producto("REC-003", "10 millones GTA V Online", "Depósito de 10 millones en tu personaje de GTA V Online. Método seguro: no modificamos la cuenta ni te pedimos la contraseña.", 6990, 30, 8, "Recargas", 3, "rec-003-1.jpg"),
                producto("REC-004", "110 diamantes Free Fire", "Recarga directa con tu ID de jugador. No necesitas entregarnos acceso a la cuenta.", 1990, 9, 3, "Recargas", 4, "rec-004-1.jpg"),
                producto("REC-005", "Bits Twitch", "Recarga de Bits para apoyar a tu streamer favorito en Twitch. Se entrega mediante código canjeable dentro de los 30 minutos siguientes al pago, en horario de atención.", 4990, 15, 5, "Recargas", 1, "rec-005-1.jpg"),
                producto("GFT-001", "Gift card PlayStation Store 100 USD", "Saldo de 100 dólares para la tienda de PlayStation. El código se canjea desde la consola o desde la web de la cuenta.", 104990, 6, 3, "Gift cards", 5, "gft-001-1.jpg"),
                producto("GFT-002", "Gift card Steam 10 USD", "Saldo de 10 dólares para tu billetera de Steam. Sirve para juegos, contenido descargable y objetos del mercado.", 11490, 15, 4, "Gift cards", 6, "gft-002-1.jpg"),
                producto("JPC-001", "Juego para PC a elección", "Eliges un título del catálogo y te enviamos el código canjeable en Steam u Origin. Escríbenos antes de pagar para confirmar disponibilidad.", 14990, 4, 5, "Juegos PC", 7, "jpc-001-1.jpg"),
                producto("CTA-001", "Cuenta premium 30 días", "Acceso premium por 30 días con garantía de reposición dentro del período contratado.", 4990, 18, 5, "Cuentas", 8, "cta-001-1.jpg"),
                producto("MER-001", "Camiseta oficial Mercury Store", "Camiseta de la tienda en tela deportiva con sublimado completo. Tallas S a XXL y tu nickname impreso si lo pides.", 29990, 8, 3, "Merch", 9, "mer-001-1.jpg"),
                producto("MER-002", "Pack de fondos de pantalla", "Diez fondos de pantalla de Mercury Store en 4K, para PC y celular. Descarga inmediata y sin costo.", 0, 100, 20, "Merch", 10, null)
        ));

        usuarios.saveAll(List.of(
                usuario("190110222", "Eliot", "Ibacache Rojas", "administrador@duoc.cl", "2000-05-12", Rol.Administrador,
                        "Región Metropolitana de Santiago", "Puente Alto", "Avenida Concha y Toro 1234", "admin123"),
                usuario("156789011", "Benjamín", "Salas Muñoz", "vendedor@duoc.cl", "1999-09-03", Rol.Vendedor,
                        "Región Metropolitana de Santiago", "Santiago", "Calle Nataniel Cox 45", "vende123"),
                usuario("210987657", "Camila", "Reyes Pino", "cliente@gmail.com", "2003-01-27", Rol.Cliente,
                        "Región de Valparaíso", "Viña del Mar", "Avenida Libertad 890", "cliente123")
        ));

        cupones.saveAll(List.of(
                new Cupon("MERCURY10", 10, "10% de descuento"),
                new Cupon("GAMER20", 20, "20% en recargas"),
                new Cupon("PRIMERA5", 5, "5% en tu primera compra")
        ));

        ordenes.saveAll(List.of(
                orden("OC-1001", "2026-08-21", "Camila Reyes", EstadoOrden.Entregado,
                        new DetalleOrden("REC-001", "1.000 monedas Fortnite", 1, 8990),
                        new DetalleOrden("GFT-001", "Gift card PlayStation Store 100 USD", 1, 104990)),
                orden("OC-1002", "2026-08-23", "Nicolás Fuentes", EstadoOrden.Pendiente,
                        new DetalleOrden("REC-003", "10 millones GTA V Online", 2, 6990)),
                orden("OC-1003", "2026-08-25", "Javiera Soto", EstadoOrden.Entregado,
                        new DetalleOrden("REC-004", "110 diamantes Free Fire", 2, 1990)),
                orden("OC-1004", "2026-08-28", "Matías Vergara", EstadoOrden.Anulado,
                        new DetalleOrden("GFT-002", "Gift card Steam 10 USD", 1, 11490)),
                orden("OC-1005", "2026-09-01", "Fernanda Lillo", EstadoOrden.Pendiente,
                        new DetalleOrden("MER-001", "Camiseta oficial Mercury Store", 1, 29990),
                        new DetalleOrden("JPC-001", "Juego para PC a elección", 1, 14990))
        ));
    }

    private Producto producto(String codigo, String nombre, String descripcion, int precio, int stock, int critico,
                              String categoria, int dibujo, String foto) {
        String base = "/img/producto-" + dibujo;
        return new Producto(codigo, nombre, descripcion, precio, stock, critico, categoria, base + ".svg",
                List.of(base + ".svg", base + "b.svg", base + "c.svg"),
                foto == null ? List.of() : List.of("/img/productos/" + foto));
    }

    private Usuario usuario(String run, String nombre, String apellidos, String correo, String nacimiento, Rol rol,
                            String region, String comuna, String direccion, String clave) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setFechaNacimiento(LocalDate.parse(nacimiento));
        u.setTipo(rol);
        u.setRegion(region);
        u.setComuna(comuna);
        u.setDireccion(direccion);
        u.setPasswordHash(encoder.encode(clave));
        return u;
    }

    private Orden orden(String numero, String fecha, String cliente, EstadoOrden estado, DetalleOrden... items) {
        Orden o = new Orden();
        o.setNumero(numero);
        o.setFecha(LocalDate.parse(fecha));
        o.setCliente(cliente);
        o.setEstado(estado);
        o.setMetodo("Transferencia");
        int total = 0;
        for (DetalleOrden d : items) {
            o.agregarItem(d);
            total += d.getCantidad() * d.getPrecio();
        }
        o.setSubtotal(total);
        o.setDescuento(0);
        o.setTotal(total);
        return o;
    }
}
