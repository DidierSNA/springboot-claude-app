package dev.didier.course.claude.springboot.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Respuesta inmutable que acompaña los datos de un usuario con un texto descriptivo.
 *
 * <p>Jackson la serializa como un objeto con el campo {@code informacion}, el objeto
 * anidado {@code user} y, solo si no es {@code null}, el objeto anidado {@code cabeceras}.
 *
 * @param informacion texto descriptivo de la respuesta
 * @param user        datos del usuario
 * @param cabeceras   cabeceras de la petición que se devuelven al cliente; se omite del
 *                    JSON y del XML cuando es {@code null}
 */
public record InformacionDto(
        String informacion,
        UserDto user,
        @JsonInclude(JsonInclude.Include.NON_NULL) CabecerasDto cabeceras) {

    /**
     * Crea la respuesta sin cabeceras.
     *
     * @param informacion texto descriptivo de la respuesta
     * @param user        datos del usuario
     */
    public InformacionDto(String informacion, UserDto user) {
        this(informacion, user, null);
    }
}
