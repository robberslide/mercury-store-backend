package cl.mercurystore.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend de Mercury Store.
 * Al arrancar levanta la API REST en http://localhost:8080
 * y la documentación Swagger en http://localhost:8080/swagger-ui.html
 */
@SpringBootApplication
public class MercuryStoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(MercuryStoreApplication.class, args);
    }
}
