package dev.didier.course.claude.springboot.controller;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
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
    void greetingRespondeEnXmlSiSeAceptaXml() throws Exception {
        mockMvc.perform(get("/api/v1/greeting").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/*/mensaje").string("Hola desde Spring Boot!"));
    }

    @Test
    void userRespondeEnXmlSiSeAceptaXml() throws Exception {
        mockMvc.perform(get("/api/v1/user").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/*/informacion").string("Información del usuario"))
                .andExpect(xpath("/*/user/nombre").string("Didier"))
                .andExpect(xpath("/*/user/apellido").string("Niño"));
    }

    @Test
    void userDtoRespondeEnXmlSiSeAceptaXml() throws Exception {
        mockMvc.perform(get("/api/v1/user-dto").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/InformacionDto/informacion").string("Información del usuario"))
                .andExpect(xpath("/InformacionDto/user/nombreCompleto").string("Didier Niño"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/greeting", "/api/v1/user", "/api/v1/user-dto",
            "/api/v1/user-response-entity", "/api/v1/hello"})
    void todosLosEndpointsRespondenJsonPorDefecto(String ruta) throws Exception {
        mockMvc.perform(get(ruta))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/greeting", "/api/v1/user", "/api/v1/user-dto",
            "/api/v1/user-response-entity", "/api/v1/hello"})
    void todosLosEndpointsRechazanTextoPlano(String ruta) throws Exception {
        mockMvc.perform(get(ruta).accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void userResponseEntityEnviaTokenJwtEnLaCabeceraXToken() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Token",
                        matchesPattern("Bearer [\\w-]+\\.[\\w-]+\\.[\\w-]+")))
                .andExpect(header().doesNotExist(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void losDemasEndpointsNoEnvianCabeceraXToken() throws Exception {
        mockMvc.perform(get("/api/v1/user-dto"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("X-Token"));
    }

    @Test
    void userResponseEntityDevuelveLasCabecerasRecibidas() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity")
                        .header("name", "Didier")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabeceras.name").value("Didier"))
                .andExpect(jsonPath("$.cabeceras.authorization").value("Bearer token-de-prueba"));
    }

    @Test
    void userResponseEntityDevuelveLasCabecerasRecibidasEnXml() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity")
                        .accept(MediaType.APPLICATION_XML)
                        .header("name", "Didier")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba"))
                .andExpect(status().isOk())
                .andExpect(xpath("/InformacionDto/cabeceras/name").string("Didier"))
                .andExpect(xpath("/InformacionDto/cabeceras/authorization").string("Bearer token-de-prueba"));
    }

    @Test
    void userResponseEntitySinCabecerasDevuelveValoresNulos() throws Exception {
        mockMvc.perform(get("/api/v1/user-response-entity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabeceras.name").value(nullValue()))
                .andExpect(jsonPath("$.cabeceras.authorization").value(nullValue()));
    }

    @Test
    void userDtoNoIncluyeElObjetoCabeceras() throws Exception {
        mockMvc.perform(get("/api/v1/user-dto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabeceras").doesNotExist());
    }

    @Test
    void helloSaludaPorElNombreDelQueryString() throws Exception {
        mockMvc.perform(get("/api/v1/hello").param("name", "Didier"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("¡Hola, Didier!"))
                .andExpect(jsonPath("$.nombre").value("Didier"))
                .andExpect(jsonPath("$.fecha").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*")));
    }

    @Test
    void helloAceptaElParametroEscritoEnLaUrl() throws Exception {
        mockMvc.perform(get("/api/v1/hello?name=Ana María"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("¡Hola, Ana María!"));
    }

    @Test
    void helloSinNombreSaludaAlMundo() throws Exception {
        mockMvc.perform(get("/api/v1/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("¡Hola, Mundo!"))
                .andExpect(jsonPath("$.nombre").value("Mundo"));
    }
}
