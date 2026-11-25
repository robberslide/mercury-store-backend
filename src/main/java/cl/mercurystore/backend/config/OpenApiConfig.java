package cl.mercurystore.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger: http://localhost:8080/swagger-ui.html
 * Para probar endpoints protegidos: POST /api/auth/login, copiar "token"
 * y pegarlo en el botón "Authorize" (sin la palabra Bearer).
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Mercury Store API",
        version = "3.0.0",
        description = "API REST de Mercury Store: productos, usuarios, órdenes, cupones y autenticación JWT con roles.",
        contact = @Contact(name = "Eliot Ibacache", url = "https://github.com/robberslide")))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
