package cl.mercurystore.backend.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("API de productos (CRUD + roles)")
class ProductosIntegracionTest extends BaseIntegracion {

    private Map<String, Object> nuevoProducto() {
        return new HashMap<>(Map.of("codigo", "rec-099", "nombre", "Pase de batalla", "descripcion", "Prueba",
                "precio", 7990, "stock", 10, "stockCritico", 2, "categoria", "Recargas"));
    }

    @Test
    @DisplayName("El catálogo es público y viene de la base de datos")
    void listarPublico() throws Exception {
        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(11)))
                .andExpect(jsonPath("$[0].codigo").exists());
        mvc.perform(get("/api/productos").param("categoria", "Gift cards"))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/productos/REC-001"))
                .andExpect(jsonPath("$.nombre").value("1.000 monedas Fortnite"));
    }

    @Test
    @DisplayName("Producto inexistente responde 404")
    void noExiste() throws Exception {
        mvc.perform(get("/api/productos/NADA-1")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe el producto NADA-1."));
    }

    @Test
    @DisplayName("El Administrador hace el CRUD completo")
    void crudAdministrador() throws Exception {
        String token = tokenDe(ADMIN);

        mvc.perform(post("/api/productos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(nuevoProducto())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("REC-099"));

        Map<String, Object> cambio = nuevoProducto();
        cambio.put("precio", 5990);
        mvc.perform(put("/api/productos/REC-099").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(cambio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(5990));

        mvc.perform(delete("/api/productos/REC-099").header("Authorization", token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/productos/REC-099")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Código repetido responde 409 y datos inválidos 400")
    void validaciones() throws Exception {
        String token = tokenDe(ADMIN);
        Map<String, Object> repetido = nuevoProducto();
        repetido.put("codigo", "REC-001");
        mvc.perform(post("/api/productos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(repetido)))
                .andExpect(status().isConflict());

        Map<String, Object> negativo = nuevoProducto();
        negativo.put("precio", -1);
        mvc.perform(post("/api/productos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(negativo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precio").value("El precio no puede ser negativo."));
    }

    @Test
    @DisplayName("Vendedor y Cliente no pueden modificar el catálogo (403); sin sesión, 401")
    void sinPermiso() throws Exception {
        for (String correo : new String[]{VENDEDOR, CLIENTE}) {
            mvc.perform(post("/api/productos").header("Authorization", tokenDe(correo))
                            .contentType(MediaType.APPLICATION_JSON).content(aJson(nuevoProducto())))
                    .andExpect(status().isForbidden());
            mvc.perform(delete("/api/productos/REC-001").header("Authorization", tokenDe(correo)))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(delete("/api/productos/REC-001")).andExpect(status().isUnauthorized());
    }
}
