package cl.mercurystore.backend.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("API de usuarios (solo Administrador)")
class UsuariosIntegracionTest extends BaseIntegracion {

    private Map<String, Object> vendedorNuevo() {
        return new HashMap<>(Map.of("run", "203456786", "nombre", "Sofía", "apellidos", "Lagos Vera",
                "correo", "sofia@duoc.cl", "tipo", "Vendedor", "region", "Región del Biobío",
                "comuna", "Concepción", "direccion", "Barros Arana 100", "password", "sofia1"));
    }

    @Test
    @DisplayName("El Administrador crea, edita (sin cambiar la clave) y elimina usuarios")
    void crud() throws Exception {
        String token = tokenDe(ADMIN);

        mvc.perform(post("/api/usuarios").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(vendedorNuevo())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("Vendedor"));

        Map<String, Object> edicion = vendedorNuevo();
        edicion.put("nombre", "Sofía Andrea");
        edicion.remove("password"); // vacía = se mantiene la contraseña actual
        mvc.perform(put("/api/usuarios/203456786").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(edicion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Sofía Andrea"));
        assertThat(login("sofia@duoc.cl", "sofia1").get("token").asText()).isNotBlank();

        mvc.perform(get("/api/usuarios").header("Authorization", token)).andExpect(jsonPath("$", hasSize(4)));
        mvc.perform(delete("/api/usuarios/203456786").header("Authorization", token)).andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios").header("Authorization", token)).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("El Administrador no puede eliminarse a sí mismo")
    void noSeEliminaASiMismo() throws Exception {
        mvc.perform(delete("/api/usuarios/190110222").header("Authorization", tokenDe(ADMIN)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Vendedor y Cliente no acceden a la gestión de usuarios")
    void rolesSinAcceso() throws Exception {
        mvc.perform(get("/api/usuarios").header("Authorization", tokenDe(VENDEDOR))).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("Authorization", tokenDe(CLIENTE))).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Un usuario eliminado pierde el acceso aunque su token siga vigente")
    void tokenDeUsuarioEliminado() throws Exception {
        String tokenCliente = tokenDe(CLIENTE);
        mvc.perform(delete("/api/usuarios/210987657").header("Authorization", tokenDe(ADMIN)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", tokenCliente)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("existe-correo es público y respeta el RUN ignorado")
    void existeCorreo() throws Exception {
        mvc.perform(get("/api/usuarios/existe-correo").param("correo", "CLIENTE@gmail.com"))
                .andExpect(jsonPath("$.existe").value(true));
        mvc.perform(get("/api/usuarios/existe-correo").param("correo", CLIENTE).param("ignorarRun", "210987657"))
                .andExpect(jsonPath("$.existe").value(false));
    }
}
