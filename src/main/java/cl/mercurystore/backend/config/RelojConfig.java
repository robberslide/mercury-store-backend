package cl.mercurystore.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Reloj inyectable: la fecha de las órdenes usa la hora de Chile y en las pruebas se puede fijar. */
@Configuration
public class RelojConfig {
    @Bean
    public Clock reloj() {
        return Clock.system(ZoneId.of("America/Santiago"));
    }
}
