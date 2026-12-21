package dev.didier.course.claude.springboot.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Valida que un texto sea un NIT (Número de Identificación Tributaria) de Colombia válido.
 *
 * <p>El NIT lo asigna la DIAN y se escribe como el número base seguido de un guion y el
 * dígito de verificación, por ejemplo {@code 800197268-4} o {@code 800.197.268-4}. La
 * validación comprueba el formato y que el dígito de verificación corresponda al número
 * base según el algoritmo de módulo 11 de la DIAN (ver {@link NitValidoValidator}).
 *
 * <p>Un valor {@code null} se considera válido, como en las demás anotaciones de Bean
 * Validation; para que el campo sea obligatorio, combínala con {@code @NotBlank}.
 */
@Documented
@Constraint(validatedBy = NitValidoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface NitValido {

    /** Mensaje por defecto si el NIT no es válido. */
    String message() default "El NIT no es válido";

    /** Grupos de validación (estándar de Bean Validation). */
    Class<?>[] groups() default {};

    /** Información adicional para quien procesa el error (estándar de Bean Validation). */
    Class<? extends Payload>[] payload() default {};
}
