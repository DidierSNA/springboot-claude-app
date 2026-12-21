package dev.didier.course.claude.springboot.validation;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas unitarias de {@link NitValido} y {@link NitValidoValidator}.
 *
 * <p>No arrancan Spring: crean un {@link Validator} de Bean Validation y validan un record de
 * prueba anotado con {@code @NitValido}.
 */
class NitValidoValidatorTests {

    /** Record mínimo para probar la anotación de forma aislada. */
    record Empresa(@NitValido String nit) {
    }

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void crearValidador() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrarValidador() {
        factory.close();
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
        "800197268, 4",   // DIAN
        "899999068, 1",   // Ecopetrol (residuo 1: el dígito es el propio residuo)
        "890321567, 0",   // ejemplo de la documentación de Oracle (residuo 0)
        "900123456, 8",   // NIT de ejemplo de la API
    })
    void calculaElDigitoDeVerificacion(String base, int digito) {
        assertThat(NitValidoValidator.calcularDigitoVerificacion(base)).isEqualTo(digito);
    }

    @ParameterizedTest
    @ValueSource(strings = {"800197268-4", "800.197.268-4", "899999068-1", " 900123456-8 "})
    void aceptaNitsValidosConOSinPuntos(String nit) {
        assertThat(validator.validate(new Empresa(nit))).isEmpty();
    }

    @Test
    void aceptaNull() {
        assertThat(validator.validate(new Empresa(null))).isEmpty();
    }

    @Test
    void rechazaDigitoDeVerificacionIncorrectoIndicandoElEsperado() {
        assertThat(mensajes("800197268-5")).containsExactly(
                "El dígito de verificación del NIT no es correcto: para 800197268 debe ser 4, "
                        + "pero se recibió 5");
    }

    @ParameterizedTest
    @ValueSource(strings = {"800197268", "800197268-", "800197268-45", "ABC197268-4", "1234-5",
            "1234567890123456-1", "800197268–4", ""})
    void rechazaFormatosIncorrectos(String nit) {
        assertThat(mensajes(nit)).containsExactly(
                "El NIT debe tener el formato número-dígito de verificación, "
                        + "por ejemplo 800197268-4 o 800.197.268-4");
    }

    @Test
    void noInterpretaExpresionesEnElValorRecibido() {
        // Un valor con aspecto de expresión del validador se rechaza por formato y el mensaje
        // no la evalúa ni la incluye.
        assertThat(mensajes("${1+1}-4")).containsExactly(
                "El NIT debe tener el formato número-dígito de verificación, "
                        + "por ejemplo 800197268-4 o 800.197.268-4");
    }

    private static Set<String> mensajes(String nit) {
        return validator.validate(new Empresa(nit)).stream()
                .map(ConstraintViolation::getMessage)
                .collect(java.util.stream.Collectors.toSet());
    }
}
