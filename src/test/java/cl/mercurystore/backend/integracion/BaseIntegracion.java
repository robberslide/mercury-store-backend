package cl.mercurystore.backend.integracion;

import cl.mercurystore.backend.config.DatosIniciales;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base de las pruebas de integración: levanta la aplicación completa
 * (controllers + seguridad JWT + services + JPA + H2 en memoria) y la
 * recorre con peticiones HTTP simuladas (MockMvc).
 * Antes de cada prueba la BD vuelve a los datos de ejemplo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class BaseIntegracion {

    protected static final String ADMIN = "administrador@duoc.cl";
    protected static final String VENDEDOR = "vendedor@duoc.cl";
    protected static final String CLIENTE = "cliente@gmail.com";

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired private DatosIniciales datos;

    @BeforeEach
    void reiniciarDatos() {
        datos.reiniciar();
    }

    /** Hace login real contra /api/auth/login y devuelve la respuesta completa. */
    protected JsonNode login(String correo, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(aJson(Map.of("correo", correo, "password", clave))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo);
    }

    protected String tokenDe(String correo) throws Exception {
        String clave = switch (correo) {
            case ADMIN -> "admin123";
            case VENDEDOR -> "vende123";
            default -> "cliente123";
        };
        return "Bearer " + login(correo, clave).get("token").asText();
    }

    protected String aJson(Object objeto) throws Exception {
        return json.writeValueAsString(objeto);
    }
}
