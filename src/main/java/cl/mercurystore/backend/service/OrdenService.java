package cl.mercurystore.backend.service;

import cl.mercurystore.backend.dto.ItemOrdenRequest;
import cl.mercurystore.backend.dto.OrdenDTO;
import cl.mercurystore.backend.dto.OrdenRequest;
import cl.mercurystore.backend.entity.*;
import cl.mercurystore.backend.exception.RecursoNoEncontradoException;
import cl.mercurystore.backend.exception.ReglaNegocioException;
import cl.mercurystore.backend.repository.OrdenRepository;
import cl.mercurystore.backend.repository.ProductoRepository;
import cl.mercurystore.backend.repository.UsuarioRepository;
import cl.mercurystore.backend.security.UsuarioSesion;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Lógica de negocio de las órdenes.
 * El navegador solo manda códigos y cantidades: precios, descuentos y totales
 * se calculan aquí con los datos de la BD, para que nadie pueda pagar menos
 * editando el carro desde las DevTools.
 */
@Service
public class OrdenService {

    private static final Set<String> METODOS_CON_COMPROBANTE = Set.of("Mach", "Transferencia");

    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final CuponService cupones;
    private final Clock reloj;

    public OrdenService(OrdenRepository ordenes, ProductoRepository productos, UsuarioRepository usuarios,
                        CuponService cupones, Clock reloj) {
        this.ordenes = ordenes;
        this.productos = productos;
        this.usuarios = usuarios;
        this.cupones = cupones;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<OrdenDTO> listar(String estado) {
        List<Orden> lista = (estado == null || estado.isBlank() || estado.equals("Todas"))
                ? ordenes.findAllByOrderByFechaDescNumeroDesc()
                : ordenes.findByEstadoOrderByFechaDescNumeroDesc(convertirEstado(estado));
        return lista.stream().map(OrdenDTO::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenDTO> mias(UsuarioSesion sesion) {
        return ordenes.findByUsuarioRunOrderByFechaDescNumeroDesc(sesion.run()).stream().map(OrdenDTO::desde).toList();
    }

    /** El personal ve cualquier orden; un cliente solo las suyas. */
    @Transactional(readOnly = true)
    public OrdenDTO buscar(String numero, UsuarioSesion sesion) {
        Orden orden = obtener(numero);
        boolean esDuenio = orden.getUsuario() != null && orden.getUsuario().getRun().equals(sesion.run());
        if (!sesion.esPersonal() && !esDuenio) {
            throw new AccessDeniedException("La orden no pertenece al usuario.");
        }
        return OrdenDTO.desde(orden);
    }

    @Transactional
    public OrdenDTO crear(OrdenRequest datos, UsuarioSesion sesion) {
        validarPago(datos);

        // 1. Junta líneas repetidas del mismo producto
        Map<String, Integer> pedido = new LinkedHashMap<>();
        for (ItemOrdenRequest item : datos.items()) {
            pedido.merge(item.codigo().trim().toUpperCase(), item.cantidad(), Integer::sum);
        }

        // 2. Revisa existencia y stock con los datos de la BD
        Orden orden = new Orden();
        int subtotal = 0;
        for (Map.Entry<String, Integer> linea : pedido.entrySet()) {
            Producto p = productos.findById(linea.getKey())
                    .orElseThrow(() -> new ReglaNegocioException("El producto " + linea.getKey() + " ya no está disponible.", true));
            int cantidad = linea.getValue();
            if (p.getStock() < cantidad) {
                throw new ReglaNegocioException("Stock insuficiente para \"" + p.getNombre() + "\": quedan "
                        + p.getStock() + " unidades.", true);
            }
            p.setStock(p.getStock() - cantidad); // 3. Descuenta stock (se guarda al cerrar la transacción)
            orden.agregarItem(new DetalleOrden(p.getCodigo(), p.getNombre(), cantidad, p.getPrecio()));
            subtotal += p.getPrecio() * cantidad;
        }

        // 4. Cupón y totales
        Optional<Cupon> cupon = cupones.buscarActivo(datos.cupon());
        if (datos.cupon() != null && !datos.cupon().isBlank() && cupon.isEmpty()) {
            throw new ReglaNegocioException("Ese cupón no existe o ya venció.");
        }
        int porcentaje = cupon.map(Cupon::getDescuento).orElse(0);
        int descuento = Math.round(subtotal * porcentaje / 100f);

        Usuario usuario = usuarios.findById(sesion.run()).orElse(null);
        orden.setNumero(siguienteNumero());
        orden.setFecha(LocalDate.now(reloj));
        orden.setEstado(EstadoOrden.Pendiente);
        orden.setUsuario(usuario);
        orden.setCliente(sesion.nombreCompleto());
        orden.setCorreo(datos.correo().trim());
        orden.setUsuarioJuego(datos.usuarioJuego().trim());
        orden.setTelefono(datos.telefono());
        orden.setMetodo(datos.metodo());
        orden.setComprobante(METODOS_CON_COMPROBANTE.contains(datos.metodo()) ? datos.comprobante().trim() : null);
        orden.setSubtotal(subtotal);
        orden.setDescuento(descuento);
        orden.setCupon(cupon.map(Cupon::getCodigo).orElse(null));
        orden.setTotal(subtotal - descuento);
        return OrdenDTO.desde(ordenes.save(orden));
    }

    /** Cambia el estado. Si se anula una orden pendiente, el stock vuelve al inventario. */
    @Transactional
    public OrdenDTO cambiarEstado(String numero, String estado) {
        Orden orden = obtener(numero);
        EstadoOrden nuevo = convertirEstado(estado);
        if (orden.getEstado() == EstadoOrden.Anulado) {
            throw new ReglaNegocioException("Una orden anulada ya no se puede modificar.");
        }
        if (nuevo == EstadoOrden.Anulado) {
            orden.getItems().forEach(item -> productos.findById(item.getCodigo() == null ? "" : item.getCodigo())
                    .ifPresent(p -> p.setStock(p.getStock() + item.getCantidad())));
        }
        orden.setEstado(nuevo);
        return OrdenDTO.desde(ordenes.save(orden));
    }

    private void validarPago(OrdenRequest datos) {
        if (METODOS_CON_COMPROBANTE.contains(datos.metodo())
                && (datos.comprobante() == null || datos.comprobante().trim().length() < 4)) {
            throw new ReglaNegocioException("Ingresa el número de comprobante de la transferencia.");
        }
    }

    private String siguienteNumero() {
        int mayor = ordenes.todosLosNumeros().stream()
                .map(n -> n.replaceAll("\\D", ""))
                .filter(n -> !n.isEmpty())
                .mapToInt(Integer::parseInt)
                .max().orElse(1000);
        return "OC-" + (Math.max(mayor, 1000) + 1);
    }

    private Orden obtener(String numero) {
        return ordenes.findById(numero == null ? "" : numero.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la orden " + numero + "."));
    }

    private static EstadoOrden convertirEstado(String estado) {
        try {
            return EstadoOrden.valueOf(estado.trim());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ReglaNegocioException("El estado \"" + estado + "\" no existe. Usa Pendiente, Entregado o Anulado.");
        }
    }
}
