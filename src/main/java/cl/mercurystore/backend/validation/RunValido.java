package cl.mercurystore.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/** Valida un RUN chileno sin puntos ni guion (módulo 11), igual que el frontend. */
@Documented
@Constraint(validatedBy = RunValidoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface RunValido {
    String message() default "RUN inválido. Escríbelo sin puntos ni guion, por ejemplo 203456786.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
