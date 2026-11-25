package cl.mercurystore.backend.integracion;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("API de órdenes (checkout, stock y estados)")
class OrdenesIntegracionTest extends BaseIntegracion {

    private Map<String, Object> compra(List<Map<String, Object>> items, String cupon) {
        Map<String, Object> datos = new HashMap<>(Map.of("items", items, "correo", CLIENTE,
                "usuarioJuego", "camiPlayer", "metodo", "Visa •••• 1111"));
        if (cupon != null) datos.put("cupon", cupon);
        return datos;
    }

    private int stockDe(String codigo) throws Exception {
        String r = mvc.perform(get("/api/productos/" + codigo)).andReturn().getResponse().getContentAsString();
        return json.readTree(r).get("stock").asInt();
    }

    @Test
    @DisplayName("El backend calcula el total con precios de la BD, aplica el cupón y descuenta stock")
    void checkoutCompleto() throws Exception {
        // REC-001 cuesta 8.990 y GFT-002 11.490. El navegador no manda precios.
        var items = List.<Map<String, Object>>of(
                Map.of("codigo", "REC-001", "cantidad", 2),
                Map.of("codigo", "GFT-002", "cantidad", 1));

        String r = mvc.perform(post("/api/ordenes").header("Authorization", tokenDe(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(compra(items, "mercury10"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value("OC-1006"))
                .andExpect(jsonPath("$.estado").value("Pendiente"))
                .andExpect(jsonPath("$.subtotal").value(29470))
                .andExpect(jsonPath("$.descuento").value(2947))
                .andExpect(jsonPath("$.total").value(26523))
                .andExpect(jsonPath("$.cliente").value("Camila Reyes Pino"))
                .andReturn().getResponse().getContentAsString();

        assertThat(stockDe("REC-001")).isEqualTo(22);
        assertThat(stockDe("GFT-002")).isEqualTo(14);

        // El cliente ve su orden y aparece en "mis órdenes"
        String numero = json.readTree(r).get("numero").asText();
        mvc.perform(get("/api/ordenes/" + numero).header("Authorization", tokenDe(CLIENTE))).andExpect(status().isOk());
        mvc.perform(get("/api/ordenes/mias").header("Authorization", tokenDe(CLIENTE))).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("No se puede comprar más que el stock disponible (409) y el stock no cambia")
    void stockInsuficiente() throws Exception {
        var items = List.<Map<String, Object>>of(Map.of("codigo", "JPC-001", "cantidad", 5)); // hay 4
        mvc.perform(post("/api/ordenes").header("Authorization", tokenDe(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(compra(items, null))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Stock insuficiente para \"Juego para PC a elección\": quedan 4 unidades."));
        assertThat(stockDe("JPC-001")).isEqualTo(4);
    }

    @Test
    @DisplayName("Comprar exige sesión; cupón inexistente se rechaza")
    void reglasCheckout() throws Exception {
        var items = List.<Map<String, Object>>of(Map.of("codigo", "REC-001", "cantidad", 1));
        mvc.perform(post("/api/ordenes").contentType(MediaType.APPLICATION_JSON).content(aJson(compra(items, null))))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ordenes").header("Authorization", tokenDe(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(compra(items, "FALSO99"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Ese cupón no existe o ya venció."));
    }

    @Test
    @DisplayName("Un cliente no puede ver órdenes ajenas ni el listado general")
    void privacidad() throws Exception {
        mvc.perform(get("/api/ordenes/OC-1001").header("Authorization", tokenDe(CLIENTE))).andExpect(status().isForbidden());
        mvc.perform(get("/api/ordenes").header("Authorization", tokenDe(CLIENTE))).andExpect(status().isForbidden());
        mvc.perform(get("/api/ordenes").header("Authorization", tokenDe(VENDEDOR)))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(5)));
        mvc.perform(get("/api/ordenes").param("estado", "Pendiente").header("Authorization", tokenDe(VENDEDOR)))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Anular una orden devuelve el stock; una anulada ya no cambia")
    void anularDevuelveStock() throws Exception {
        var items = List.<Map<String, Object>>of(Map.of("codigo", "REC-004", "cantidad", 3));
        String r = mvc.perform(post("/api/ordenes").header("Authorization", tokenDe(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(compra(items, null))))
                .andReturn().getResponse().getContentAsString();
        JsonNode orden = json.readTree(r);
        assertThat(stockDe("REC-004")).isEqualTo(6);

        String url = "/api/ordenes/" + orden.get("numero").asText() + "/estado";
        mvc.perform(patch(url).header("Authorization", tokenDe(VENDEDOR))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(Map.of("estado", "Anulado"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Anulado"));
        assertThat(stockDe("REC-004")).isEqualTo(9);

        mvc.perform(patch(url).header("Authorization", tokenDe(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(Map.of("estado", "Entregado"))))
                .andExpect(status().isBadRequest());
        // El cliente no puede cambiar estados
        mvc.perform(patch("/api/ordenes/OC-1002/estado").header("Authorization", tokenDe(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(aJson(Map.of("estado", "Entregado"))))
                .andExpect(status().isForbidden());
    }
}
