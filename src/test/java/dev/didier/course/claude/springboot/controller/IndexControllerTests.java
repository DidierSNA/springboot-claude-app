package dev.didier.course.claude.springboot.controller;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de integración de {@link IndexController}.
 *
 * <p>Arrancan el contexto completo de Spring con {@link SpringBootTest} y simulan
 * el servidor HTTP con {@link MockMvc}, sin abrir un puerto real.
 */
@SpringBootTest
@AutoConfigureMockMvc
class IndexControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void greetingDevuelveMensajeYFecha() throws Exception {
        mockMvc.perform(get("/api/v1/greeting"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Hola desde Spring Boot!"))
                .andExpect(jsonPath("$.fecha").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*")));
    }

    @Test
    void greetingNoAceptaPost() throws Exception {
        mockMvc.perform(post("/api/v1/greeting"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void rutaAnteriorYaNoExiste() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isNotFound());
    }

    @Test
    void userDevuelveDatosDelUsuario() throws Exception {
        mockMvc.perform(get("/api/v1/user"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.informacion").value("Información del usuario"))
                .andExpect(jsonPath("$.user.fecha").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}")))
                .andExpect(jsonPath("$.user.nombre").value("Didier"))
                .andExpect(jsonPath("$.user.apellido").value("Niño"))
                .andExpect(jsonPath("$.user.email").value("didier@example.com"))
                .andExpect(jsonPath("$.user.tiempo").value(matchesPattern("\\d{2}:\\d{2}:\\d{2}.*")));
    }

    @Test
    void userRechazaAcceptDistintoDeJson() throws Exception {
        mockMvc.perform(get("/api/v1/user").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void userDtoDevuelveElUsuarioSerializado() throws Exception {
        mockMvc.perform(get("/api/v1/user-dto"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.informacion").value("Información del usuario"))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.nombre").value("Didier"))
                .andExpect(jsonPath("$.user.apellido").value("Niño"))
                .andExpect(jsonPath("$.user.nombreCompleto").value("Didier Niño"))
                .andExpect(jsonPath("$.user.email").value("didier@example.com"))
                .andExpect(jsonPath("$.user.telefono").value("+57 300 123 4567"))
                .andExpect(jsonPath("$.user.activo").value(true))
                .andExpect(jsonPath("$.user.fecha").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}")))
                .andExpect(jsonPath("$.user.tiempo").value(matchesPattern("\\d{2}:\\d{2}:\\d{2}.*")));
    }

    @Test
    void userResponseEntityDevuelveLaInformacionDelUsuario() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.informacion").value("Información del usuario"))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.nombre").value("Didier"))
                .andExpect(jsonPath("$.user.apellido").value("Niño"))
                .andExpect(jsonPath("$.user.nombreCompleto").value("Didier Niño"))
                .andExpect(jsonPath("$.user.email").value("didier@example.com"))
                .andExpect(jsonPath("$.user.telefono").value("+57 300 123 4567"))
                .andExpect(jsonPath("$.user.activo").value(true))
                .andExpect(jsonPath("$.user.fecha").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}")))
                .andExpect(jsonPath("$.user.tiempo").value(matchesPattern("\\d{2}:\\d{2}:\\d{2}.*")));
    }

    @Test
    void userResponseEntityRespondeEnJsonSiSeAceptaJson() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.informacion").value("Información del usuario"))
                .andExpect(jsonPath("$.user.nombre").value("Didier"));
    }

    @Test
    void userResponseEntityRespondeEnXmlSiSeAceptaXml() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/InformacionDto/informacion").string("Información del usuario"))
                .andExpect(xpath("/InformacionDto/user/nombre").string("Didier"))
                .andExpect(xpath("/InformacionDto/user/nombreCompleto").string("Didier Niño"))
                .andExpect(xpath("/InformacionDto/user/activo").string("true"));
    }

    @Test
    void userResponseEntityRechazaFormatosNoAdmitidos() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable());
    }
}
