package cl.mercurystore.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RunValidoValidator implements ConstraintValidator<RunValido, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        if (valor == null || valor.isBlank()) return true; // @NotBlank se encarga del vacío
        return esValido(valor);
    }

    public static boolean esValido(String valor) {
        String run = valor.trim().toUpperCase();
        if (!run.matches("^[0-9]{6,8}[0-9K]$")) return false;

        String cuerpo = run.substring(0, run.length() - 1);
        char verificador = run.charAt(run.length() - 1);

        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo == 7 ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : Character.forDigit(resto, 10);
        return verificador == esperado;
    }
}
