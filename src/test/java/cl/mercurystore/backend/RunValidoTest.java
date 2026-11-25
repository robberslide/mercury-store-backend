package cl.mercurystore.backend;

import cl.mercurystore.backend.validation.RunValidoValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RunValidoTest {
    @Test
    void validaModulo11() {
        assertThat(RunValidoValidator.esValido("203456786")).isTrue();
        assertThat(RunValidoValidator.esValido("190110222")).isTrue();
        assertThat(RunValidoValidator.esValido("203456787")).isFalse();
        assertThat(RunValidoValidator.esValido("20.345.678-6")).isFalse();
    }
}
