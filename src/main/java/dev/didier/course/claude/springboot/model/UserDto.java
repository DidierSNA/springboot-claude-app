package dev.didier.course.claude.springboot.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.didier.course.claude.springboot.validation.NitValido;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Objeto de transferencia de datos (DTO) inmutable con la información de un usuario que
 * expone la API.
 *
 * <p>Al ser un {@code record}, Java genera automáticamente el constructor, los métodos de
 * acceso ({@code nombre()}, {@code email()}…), {@code equals}, {@code hashCode} y
 * {@code toString}. Jackson serializa cada componente como un campo del JSON.
 *
 * <p>Las anotaciones de Jakarta Bean Validation definen las reglas de los datos de contacto.
 * Solo se comprueban cuando el parámetro del controlador lleva {@code @Valid}, como en
 * {@code POST /api/v1/usuarios}; si alguna falla, la petición responde
 * {@code 400 Bad Request} con el detalle de cada error.
 *
 * @param id       identificador del usuario
 * @param nombre   nombre; obligatorio, entre 3 y 18 caracteres
 * @param apellido apellido; obligatorio, entre 2 y 10 caracteres
 * @param email    correo electrónico; obligatorio y con formato válido según el
 *                 validador {@code @Email}
 * @param telefono número de teléfono de Colombia; obligatorio, exactamente 10 dígitos
 * @param nit      NIT (Número de Identificación Tributaria) de Colombia; opcional. Si se envía,
 *                 debe tener el formato {@code número-dígito} (con o sin puntos) y un dígito
 *                 de verificación correcto, según la validación personalizada {@link NitValido}
 * @param activo   si la cuenta está activa
 * @param fecha    fecha de la consulta o del registro
 * @param tiempo   hora de la consulta o del registro
 */
public record UserDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 18, message = "El nombre debe tener entre {min} y {max} caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 10, message = "El apellido debe tener entre {min} y {max} caracteres")
        String apellido,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^\\d{10}$",
                message = "El teléfono debe tener exactamente 10 dígitos numéricos")
        String telefono,

        @NitValido
        String nit,

        boolean activo,
        LocalDate fecha,
        LocalTime tiempo) {

    /**
     * Devuelve el nombre y el apellido juntos. No es un componente del record, así que
     * {@link JsonProperty} le indica a Jackson que lo incluya en el JSON como
     * {@code nombreCompleto}.
     *
     * @return nombre completo del usuario
     */
    @JsonProperty("nombreCompleto")
    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}
