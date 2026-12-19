package dev.didier.course.claude.springboot.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
