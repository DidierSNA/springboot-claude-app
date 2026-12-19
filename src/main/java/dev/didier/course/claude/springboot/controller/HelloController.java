package dev.didier.course.claude.springboot.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hello")
public class HelloController {

    @GetMapping
    public Map<String, Object> handleGet() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Hola desde Spring Boot!");
        respuesta.put("fecha", LocalDateTime.now());
        return respuesta;
    }
}
