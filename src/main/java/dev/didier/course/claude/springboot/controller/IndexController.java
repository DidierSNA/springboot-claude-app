package dev.didier.course.claude.springboot.controller;

import dev.didier.course.claude.springboot.model.UserDto;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador principal de la API (versión 1).
 */
@RestController
@RequestMapping("/api/v1")
public class IndexController {

    /**
     * Devuelve un saludo junto con la fecha y hora actuales.
     *
     * @return mapa con los campos {@code mensaje} y {@code fecha}
     */
    @GetMapping("/greeting")
    public Map<String, Object> greeting() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Hola desde Spring Boot!");
        respuesta.put("fecha", LocalDateTime.now());
        return respuesta;
    }

    /**
     * Devuelve los datos de un usuario de ejemplo junto con la fecha y la hora actuales.
     *
     * <p>El tipo de contenido se define en {@code produces} y el código HTTP en
     * {@link ResponseStatus}; ambos pueden cambiarse en las anotaciones.
     *
     * @return mapa con el texto {@code informacion} y el objeto {@code user}, que
     *         contiene {@code fecha}, {@code nombre}, {@code apellido}, {@code email}
     *         y {@code tiempo}
     */
    @GetMapping(path = "/user", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> user() {
        Map<String, Object> usuario = new LinkedHashMap<>();
        usuario.put("fecha", LocalDate.now());
        usuario.put("nombre", "Didier");
        usuario.put("apellido", "Niño");
        usuario.put("email", "didier@example.com");
        usuario.put("tiempo", LocalTime.now());

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("informacion", "Información del usuario");
        respuesta.put("user", usuario);
        return respuesta;
    }

    /**
     * Devuelve los datos de un usuario de ejemplo usando la clase {@link UserDto}
     * en lugar de un mapa. Jackson serializa el objeto a JSON a partir de sus getters.
     *
     * @return mapa con el texto {@code informacion} y el objeto {@code user}, que
     *         es el {@link UserDto} serializado
     */
    @GetMapping(path = "/user-dto", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> userDto() {
        UserDto usuario = new UserDto(1L, "Didier", "Niño", "didier@example.com",
                "+57 300 123 4567", true, LocalDate.now(), LocalTime.now());

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("informacion", "Información del usuario");
        respuesta.put("user", usuario);
        return respuesta;
    }
}
