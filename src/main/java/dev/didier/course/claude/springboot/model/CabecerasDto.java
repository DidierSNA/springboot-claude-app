package dev.didier.course.claude.springboot.model;

/**
 * Cabeceras recibidas en la petición del cliente que se devuelven en la respuesta.
 *
 * <p>Si el cliente no envía alguna de ellas, su valor es {@code null}.
 *
 * @param name          valor de la cabecera {@code name}
 * @param authorization valor de la cabecera {@code Authorization}
 */
public record CabecerasDto(String name, String authorization) {
}
