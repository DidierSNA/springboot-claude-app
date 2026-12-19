package dev.didier.course.claude.springboot.model;

import com.fasterxml.jackson.annotation.JsonProperty;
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
 * @param id       identificador del usuario
 * @param nombre   nombre
 * @param apellido apellido
 * @param email    correo electrónico
 * @param telefono número de teléfono
 * @param activo   si la cuenta está activa
 * @param fecha    fecha de la consulta
 * @param tiempo   hora de la consulta
 */
public record UserDto(
        Long id,
        String nombre,
        String apellido,
        String email,
        String telefono,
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
