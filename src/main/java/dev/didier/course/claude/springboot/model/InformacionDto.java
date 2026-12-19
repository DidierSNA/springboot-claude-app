package dev.didier.course.claude.springboot.model;

/**
 * Respuesta inmutable que acompaña los datos de un usuario con un texto descriptivo.
 *
 * <p>Jackson la serializa como un objeto JSON con el campo {@code informacion} y el
 * objeto anidado {@code user}.
 *
 * @param informacion texto descriptivo de la respuesta
 * @param user        datos del usuario
 */
public record InformacionDto(String informacion, UserDto user) {
}
