package dev.didier.course.claude.springboot.controller;

import static org.hamcrest.Matchers.hasItem;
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
                .andExpect(jsonPath("$.user.telefono").value("3001234567"))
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
                .andExpect(jsonPath("$.user.telefono").value("3001234567"))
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

    @Test
    void handlePostDevuelveElProductoRecibido() throws Exception {
        String producto = """
                {"nombre": "Teclado", "precio": 149900.50, "cantidad": 3}
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producto))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nombre").value("Teclado"))
                .andExpect(jsonPath("$.precio").value(149900.50))
                .andExpect(jsonPath("$.cantidad").value(3));
    }

    @Test
    void handlePostAceptaYDevuelveXml() throws Exception {
        String producto = """
                <ProductoDto>
                  <nombre>Mouse</nombre>
                  <precio>59900</precio>
                  <cantidad>10</cantidad>
                </ProductoDto>
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_XML)
                        .accept(MediaType.APPLICATION_XML)
                        .content(producto))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/ProductoDto/nombre").string("Mouse"))
                .andExpect(xpath("/ProductoDto/precio").string("59900"))
                .andExpect(xpath("/ProductoDto/cantidad").string("10"));
    }

    @Test
    void handlePostRechazaJsonMalFormado() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Teclado\", "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.error").value("El cuerpo de la petición está vacío o mal formado"))
                .andExpect(jsonPath("$.ruta").value("/api/v1/productos"));
    }

    @Test
    void handlePostRechazaTiposDeContenidoNoAdmitidos() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Teclado"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value("Tipo de contenido no admitido"))
                .andExpect(jsonPath("$.errores[0].mensaje").value(
                        "El tipo de contenido 'text/plain' no está admitido. "
                                + "Tipos admitidos: application/json, application/xml"));
    }

    @Test
    void productosNoAceptaGet() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW, "POST"))
                .andExpect(jsonPath("$.error").value("Método no permitido"))
                .andExpect(jsonPath("$.errores[0].mensaje").value(
                        "El método 'GET' no está permitido en esta ruta. Métodos admitidos: POST"));
    }

    @Test
    void handlePostRechazaValoresQueNoCumplenLasValidaciones() throws Exception {
        String producto = """
                {"nombre": "", "precio": -5, "cantidad": 0}
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.error").value("Los datos enviados no son válidos"))
                .andExpect(jsonPath("$.ruta").value("/api/v1/productos"))
                .andExpect(jsonPath("$.errores.length()").value(3))
                .andExpect(jsonPath("$.errores[0].campo").value("cantidad"))
                .andExpect(jsonPath("$.errores[0].valorRecibido").value(0))
                .andExpect(jsonPath("$.errores[0].mensaje").value("La cantidad debe ser como mínimo 1"))
                .andExpect(jsonPath("$.errores[1].campo").value("nombre"))
                .andExpect(jsonPath("$.errores[1].valorRecibido").value(""))
                .andExpect(jsonPath("$.errores[1].mensaje").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errores[2].campo").value("precio"))
                .andExpect(jsonPath("$.errores[2].valorRecibido").value(-5))
                .andExpect(jsonPath("$.errores[2].mensaje").value("El precio debe ser mayor que 0"));
    }

    @Test
    void handlePostRechazaCamposFaltantes() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].mensaje").value("La cantidad es obligatoria"))
                .andExpect(jsonPath("$.errores[1].mensaje").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errores[2].mensaje").value("El precio es obligatorio"));
    }

    @Test
    void handlePostRechazaLimitesDeTamanoYDecimales() throws Exception {
        String producto = """
                {"nombre": "%s", "precio": 10.999, "cantidad": 10001}
                """.formatted("x".repeat(101));

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].mensaje").value("La cantidad debe ser como máximo 10000"))
                .andExpect(jsonPath("$.errores[1].mensaje").value("El nombre debe tener como máximo 100 caracteres"))
                .andExpect(jsonPath("$.errores[2].mensaje").value(
                        "El precio admite como máximo 10 dígitos enteros y 2 decimales"));
    }

    @Test
    void handlePostIndicaElTipoEsperadoYElValorRecibido() throws Exception {
        String producto = """
                {"nombre": "Teclado", "precio": "abc", "cantidad": 3}
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("precio"))
                .andExpect(jsonPath("$.errores[0].valorRecibido").value("abc"))
                .andExpect(jsonPath("$.errores[0].mensaje").value(
                        "El campo 'precio' debe ser de tipo número decimal, pero se recibió 'abc'"));
    }

    @Test
    void handlePostRechazaDecimalesEnCamposEnteros() throws Exception {
        String producto = """
                {"nombre": "Teclado", "precio": 10, "cantidad": 3.5}
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("cantidad"))
                .andExpect(jsonPath("$.errores[0].mensaje").value(
                        "El campo 'cantidad' debe ser de tipo número entero, pero se recibió '3.5'"));
    }

    @Test
    void handlePostValidaTambienElCuerpoEnXml() throws Exception {
        String producto = """
                <ProductoDto>
                  <nombre>Mouse</nombre>
                  <precio>-1</precio>
                  <cantidad>10</cantidad>
                </ProductoDto>
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_XML)
                        .content(producto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("precio"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El precio debe ser mayor que 0"));
    }

    @Test
    void handlePostUsuarioDevuelveElUsuarioRegistrado() throws Exception {
        String usuario = """
                {"id": 7, "nombre": "Didier", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "3001234567", "activo": true}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nombre").value("Didier"))
                .andExpect(jsonPath("$.apellido").value("Niño"))
                .andExpect(jsonPath("$.nombreCompleto").value("Didier Niño"))
                .andExpect(jsonPath("$.email").value("didier@example.com"))
                .andExpect(jsonPath("$.telefono").value("3001234567"))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.fecha").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}")))
                .andExpect(jsonPath("$.tiempo").value(matchesPattern("\\d{2}:\\d{2}:\\d{2}.*")));
    }

    @Test
    void handlePostUsuarioAceptaLosLimitesDeLongitud() throws Exception {
        String usuario = """
                {"nombre": "Ana", "apellido": "Ro", "email": "ana@correo.com.co",
                 "telefono": "6011234567"}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreCompleto").value("Ana Ro"))
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    void handlePostUsuarioRechazaDatosQueNoCumplenLasValidaciones() throws Exception {
        String usuario = """
                {"nombre": "Al", "apellido": "Rodríguezzz", "email": "didier.example.com",
                 "telefono": "300 123 45"}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Los datos enviados no son válidos"))
                .andExpect(jsonPath("$.ruta").value("/api/v1/usuarios"))
                .andExpect(jsonPath("$.errores.length()").value(4))
                .andExpect(jsonPath("$.errores[0].campo").value("apellido"))
                .andExpect(jsonPath("$.errores[0].valorRecibido").value("Rodríguezzz"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El apellido debe tener entre 2 y 10 caracteres"))
                .andExpect(jsonPath("$.errores[1].campo").value("email"))
                .andExpect(jsonPath("$.errores[1].valorRecibido").value("didier.example.com"))
                .andExpect(jsonPath("$.errores[1].mensaje").value("El email no tiene un formato válido"))
                .andExpect(jsonPath("$.errores[2].campo").value("nombre"))
                .andExpect(jsonPath("$.errores[2].valorRecibido").value("Al"))
                .andExpect(jsonPath("$.errores[2].mensaje").value("El nombre debe tener entre 3 y 18 caracteres"))
                .andExpect(jsonPath("$.errores[3].campo").value("telefono"))
                .andExpect(jsonPath("$.errores[3].valorRecibido").value("300 123 45"))
                .andExpect(jsonPath("$.errores[3].mensaje").value(
                        "El teléfono debe tener exactamente 10 dígitos numéricos"));
    }

    @Test
    void handlePostUsuarioRechazaNombreDemasiadoLargo() throws Exception {
        String usuario = """
                {"nombre": "%s", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "3001234567"}
                """.formatted("x".repeat(19));

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.length()").value(1))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El nombre debe tener entre 3 y 18 caracteres"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"300123456", "30012345678", "300-123-456", "+573001234567", "abcdefghij"})
    void handlePostUsuarioRechazaTelefonosQueNoTienen10Digitos(String telefono) throws Exception {
        String usuario = """
                {"nombre": "Didier", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "%s"}
                """.formatted(telefono);

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("telefono"))
                .andExpect(jsonPath("$.errores[0].valorRecibido").value(telefono));
    }

    @ParameterizedTest
    @ValueSource(strings = {"didier", "didier@", "@example.com", "didier@@example.com", "didier @example.com"})
    void handlePostUsuarioRechazaEmailsMalFormados(String email) throws Exception {
        String usuario = """
                {"nombre": "Didier", "apellido": "Niño", "email": "%s", "telefono": "3001234567"}
                """.formatted(email);

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("email"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El email no tiene un formato válido"));
    }

    @Test
    void handlePostUsuarioRechazaCamposFaltantes() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[?(@.campo == 'nombre')].mensaje", hasItem("El nombre es obligatorio")))
                .andExpect(jsonPath("$.errores[?(@.campo == 'apellido')].mensaje", hasItem("El apellido es obligatorio")))
                .andExpect(jsonPath("$.errores[?(@.campo == 'email')].mensaje", hasItem("El email es obligatorio")))
                .andExpect(jsonPath("$.errores[?(@.campo == 'telefono')].mensaje", hasItem("El teléfono es obligatorio")));
    }

    @Test
    void userDtoDeLosGetNoSeValida() throws Exception {
        mockMvc.perform(get("/api/v1/user-dto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.telefono").value("3001234567"));
    }

    @Test
    void handlePostUsuarioAceptaUnNitValido() throws Exception {
        String usuario = """
                {"nombre": "Didier", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "3001234567", "nit": "800.197.268-4"}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nit").value("800.197.268-4"));
    }

    @Test
    void handlePostUsuarioRechazaNitConDigitoDeVerificacionIncorrecto() throws Exception {
        String usuario = """
                {"nombre": "Didier", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "3001234567", "nit": "800197268-5"}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.length()").value(1))
                .andExpect(jsonPath("$.errores[0].campo").value("nit"))
                .andExpect(jsonPath("$.errores[0].valorRecibido").value("800197268-5"))
                .andExpect(jsonPath("$.errores[0].mensaje").value(
                        "El dígito de verificación del NIT no es correcto: para 800197268 debe ser 4, "
                                + "pero se recibió 5"));
    }

    @Test
    void handlePostUsuarioRechazaNitMalFormado() throws Exception {
        String usuario = """
                {"nombre": "Didier", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "3001234567", "nit": "800197268"}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("nit"))
                .andExpect(jsonPath("$.errores[0].mensaje").value(
                        "El NIT debe tener el formato número-dígito de verificación, "
                                + "por ejemplo 800197268-4 o 800.197.268-4"));
    }

    @Test
    void handlePostUsuarioSinNitEsValido() throws Exception {
        String usuario = """
                {"nombre": "Didier", "apellido": "Niño", "email": "didier@example.com",
                 "telefono": "3001234567"}
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuario))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nit").value(nullValue()));
    }

    @Test
    void userDtoIncluyeElNitDeEjemplo() throws Exception {
        mockMvc.perform(get("/api/v1/user-dto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.nit").value("900123456-8"));
    }
}
