package dev.didier.course.claude.springboot.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;

/**
 * Lógica de la anotación {@link NitValido}.
 *
 * <p>Pasos:
 * <ol>
 *   <li>Quita los puntos separadores de miles ({@code 800.197.268-4} → {@code 800197268-4}).</li>
 *   <li>Comprueba el formato: de 5 a 15 dígitos, un guion y un dígito de verificación.</li>
 *   <li>Calcula el dígito de verificación del número base con
 *       {@link #calcularDigitoVerificacion(String)} y lo compara con el recibido.</li>
 * </ol>
 *
 * <p>Cada fallo genera un mensaje propio. Los valores del usuario se pasan como parámetros
 * del mensaje ({@code addMessageParameter}) y no se concatenan a la plantilla, para que no se
 * interpreten como expresiones del validador.
 */
public class NitValidoValidator implements ConstraintValidator<NitValido, String> {

    /** Número base de 5 a 15 dígitos, guion y dígito de verificación. */
    private static final Pattern FORMATO = Pattern.compile("^(\\d{5,15})-(\\d)$");

    /** Pesos que la DIAN aplica a cada dígito del número base, de derecha a izquierda. */
    private static final int[] PESOS = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67, 71};

    @Override
    public boolean isValid(String nit, ConstraintValidatorContext context) {
        if (nit == null) {
            return true;
        }

        Matcher partes = FORMATO.matcher(nit.trim().replace(".", ""));
        if (!partes.matches()) {
            return rechazar(context,
                    "El NIT debe tener el formato número-dígito de verificación, "
                            + "por ejemplo 800197268-4 o 800.197.268-4",
                    null);
        }

        String base = partes.group(1);
        int recibido = Integer.parseInt(partes.group(2));
        int esperado = calcularDigitoVerificacion(base);
        if (recibido != esperado) {
            return rechazar(context,
                    "El dígito de verificación del NIT no es correcto: para {base} debe ser "
                            + "{esperado}, pero se recibió {recibido}",
                    new Object[] {"base", base, "esperado", esperado, "recibido", recibido});
        }
        return true;
    }

    /**
     * Calcula el dígito de verificación de un NIT con el algoritmo de la DIAN.
     *
     * <ol>
     *   <li>Multiplica cada dígito del número base, empezando por la derecha, por los pesos
     *       3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67 y 71.</li>
     *   <li>Suma los productos y calcula el residuo de dividir entre 11.</li>
     *   <li>Si el residuo es 0 o 1, ese es el dígito; si no, el dígito es 11 menos el
     *       residuo.</li>
     * </ol>
     *
     * <p>Ejemplo: para {@code 800197268} (NIT de la DIAN) la suma es 733, el residuo 7 y el
     * dígito {@code 11 - 7 = 4}.
     *
     * @param base número base del NIT, de 1 a 15 dígitos
     * @return dígito de verificación, de 0 a 9
     */
    public static int calcularDigitoVerificacion(String base) {
        int suma = 0;
        for (int i = 0; i < base.length(); i++) {
            int digito = base.charAt(base.length() - 1 - i) - '0';
            suma += digito * PESOS[i];
        }
        int residuo = suma % 11;
        return residuo <= 1 ? residuo : 11 - residuo;
    }

    /** Sustituye el mensaje por defecto por uno específico del fallo. */
    private static boolean rechazar(ConstraintValidatorContext context, String plantilla,
            Object[] parametros) {
        context.disableDefaultConstraintViolation();
        HibernateConstraintValidatorContext hibernate =
                context.unwrap(HibernateConstraintValidatorContext.class);
        if (parametros != null) {
            for (int i = 0; i < parametros.length; i += 2) {
                hibernate.addMessageParameter((String) parametros[i], parametros[i + 1]);
            }
        }
        hibernate.buildConstraintViolationWithTemplate(plantilla).addConstraintViolation();
        return false;
    }
}
