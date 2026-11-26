package cl.mercurystore.backend.bd;

import cl.mercurystore.backend.config.DatosIniciales;
import cl.mercurystore.backend.entity.Usuario;
import cl.mercurystore.backend.repository.CuponRepository;
import cl.mercurystore.backend.repository.OrdenRepository;
import cl.mercurystore.backend.repository.ProductoRepository;
import cl.mercurystore.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Revisa que la BD arranque con los datos de la tienda y que las contraseñas queden cifradas. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Base de datos: datos iniciales y contraseñas")
class DatosInicialesBDTest {

    @Autowired private DatosIniciales datos;
    @Autowired private ProductoRepository productos;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private OrdenRepository ordenes;
    @Autowired private CuponRepository cupones;
    @Autowired private PasswordEncoder encoder;

    @BeforeEach
    void reiniciar() {
        datos.reiniciar();
    }

    @Test
    @DisplayName("Carga 11 productos, 3 usuarios, 5 órdenes y 3 cupones")
    void cantidades() {
        assertThat(productos.count()).isEqualTo(11);
        assertThat(usuarios.count()).isEqualTo(3);
        assertThat(ordenes.count()).isEqualTo(5);
        assertThat(cupones.count()).isEqualTo(3);
    }

    @Test
    @DisplayName("Las contraseñas se guardan con BCrypt, nunca en texto plano")
    void clavesCifradas() {
        Usuario admin = usuarios.findByCorreoIgnoreCase("administrador@duoc.cl").orElseThrow();
        assertThat(admin.getPasswordHash()).startsWith("$2a$").isNotEqualTo("admin123");
        assertThat(encoder.matches("admin123", admin.getPasswordHash())).isTrue();
        assertThat(encoder.matches("otra", admin.getPasswordHash())).isFalse();
    }

    @Test
    @DisplayName("Restablecer deja la BD igual que al inicio aunque se hayan borrado datos")
    void reiniciarRestaura() {
        productos.deleteById("REC-001");
        assertThat(productos.count()).isEqualTo(10);
        datos.reiniciar();
        assertThat(productos.count()).isEqualTo(11);
        assertThat(ordenes.findById("OC-1001").orElseThrow().getItems()).hasSize(2);
    }
}
