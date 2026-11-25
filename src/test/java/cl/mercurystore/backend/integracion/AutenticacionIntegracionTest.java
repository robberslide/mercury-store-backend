package cl.mercurystore.backend.integracion;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Autenticación JWT")
class AutenticacionIntegracionTest extends BaseIntegracion {

    @Test
    @DisplayName("Login correcto entrega token de acceso, de renovación y datos sin contraseña")
    void loginCorrecto() throws Exception {
        JsonNode r = login(ADMIN, "admin123");
        assertThat(r.get("token").asText()).isNotBlank();
        assertThat(r.get("refreshToken").asText()).isNotBlank();
        assertThat(r.get("usuario").get("tipo").asText()).isEqualTo("Administrador");
        assertThat(r.get("usuario").has("password")).isFalse();
        assertThat(r.get("usuario").has("passwordHash")).isFalse();
    }

    @Test
    @DisplayName("Login con clave incorrecta responde 401 con mensaje")
    void loginIncorrecto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(aJson(Map.of("correo", ADMIN, "password", "otra"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("El correo o la contraseña no coinciden con ninguna cuenta."));
    }

    @Test
    @DisplayName("/api/auth/me devuelve el usuario del token (así se recupera la sesión al recargar)")
    void meConToken() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", tokenDe(CLIENTE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(CLIENTE))
                .andExpect(jsonPath("$.tipo").value("Cliente"));
    }

    @Test
    @DisplayName("Sin token o con token adulterado responde 401")
    void sinTokenOAdulterado() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());

        String token = tokenDe(CLIENTE);
        String adulterado = token.substring(0, token.length() - 3) + "abc";
        mvc.perform(get("/api/auth/me").header("Authorization", adulterado))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    @DisplayName("El token de renovación entrega un par nuevo, pero no sirve como token de acceso")
    void renovacion() throws Exception {
        JsonNode sesion = login(VENDEDOR, "vende123");
        String refresh = sesion.get("refreshToken").asText();

        String cuerpo = mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(aJson(Map.of("refreshToken", refresh))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String nuevoAcceso = json.readTree(cuerpo).get("token").asText();

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + nuevoAcceso))
                .andExpect(status().isOk());
        // Usar el refresh como acceso está prohibido
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + refresh))
                .andExpect(status().isUnauthorized());
        // Y el de acceso no sirve para renovar
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(aJson(Map.of("refreshToken", nuevoAcceso))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("El registro público crea siempre un Cliente aunque pida otro rol, y cifra la clave")
    void registroSiempreCliente() throws Exception {
        Map<String, Object> nuevo = new HashMap<>(Map.of(
                "run", "203456786", "nombre", "Pedro", "apellidos", "Rojas Díaz",
                "correo", "pedro@gmail.com", "region", "Región del Maule", "comuna", "Talca",
                "direccion", "Calle Uno 123", "password", "pedro1", "tipo", "Administrador"));

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(aJson(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("Cliente"));

        assertThat(login("pedro@gmail.com", "pedro1").get("usuario").get("tipo").asText()).isEqualTo("Cliente");
    }

    @Test
    @DisplayName("Registro con RUN inválido o correo repetido se rechaza")
    void registroInvalido() throws Exception {
        Map<String, Object> malo = new HashMap<>(Map.of(
                "run", "12345678K", "nombre", "Ana", "apellidos", "Pérez", "correo", "ana@gmail.com",
                "region", "Región del Maule", "comuna", "Talca", "direccion", "Calle 1", "password", "abcd"));
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(aJson(malo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.run").exists());

        malo.put("run", "203456786");
        malo.put("correo", CLIENTE);
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(aJson(malo)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya hay una cuenta con ese correo."));
    }
}
