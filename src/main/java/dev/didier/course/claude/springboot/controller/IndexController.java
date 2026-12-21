package dev.didier.course.claude.springboot.controller;

import dev.didier.course.claude.springboot.model.CabecerasDto;
import dev.didier.course.claude.springboot.model.InformacionDto;
import dev.didier.course.claude.springboot.model.ProductoDto;
import dev.didier.course.claude.springboot.model.UserDto;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador principal de la API (versión 1).
 */
@RestController
@RequestMapping("/api/v1")
public class IndexController {

    /**
     * Nombre de la cabecera personalizada en la que {@link #userResponseEntity()} envía el
     * token. El prefijo {@code X-} indica, por convención, que no es una cabecera estándar.
     */
    private static final String CABECERA_TOKEN = "X-Token";

    /**
     * Token JWT de ejemplo (firmado con HS256) que se envía en la cabecera
     * {@value #CABECERA_TOKEN} de {@link #userResponseEntity()}. Es un valor fijo solo para el
     * curso: no se genera ni se valida, y no debe usarse para autenticar.
     */
    private static final String TOKEN_JWT_EJEMPLO =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"
            + ".eyJzdWIiOiIxIiwibm9tYnJlIjoiRGlkaWVyIiwiZW1haWwiOiJkaWRpZXJAZXhhbXBsZS5jb20iLCJpYXQiOjE3NjYxMDI0MDB9"
            + ".3iPj0s8z70-TSOObz81iR7mK_Lz8eKOJwNGpxoWpnIE";

    /**
     * Devuelve un saludo junto con la fecha y hora actuales, en JSON o XML según la
     * cabecera {@code Accept}.
     *
     * @return mapa con los campos {@code mensaje} y {@code fecha}
     */
    @GetMapping(path = "/greeting",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Map<String, Object> greeting() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Hola desde Spring Boot!");
        respuesta.put("fecha", LocalDateTime.now());
        return respuesta;
    }

    /**
     * Devuelve los datos de un usuario de ejemplo junto con la fecha y la hora actuales.
     *
     * <p>Los tipos de contenido admitidos (JSON y XML, elegidos según la cabecera
     * {@code Accept}) se definen en {@code produces} y el código HTTP en
     * {@link ResponseStatus}; ambos pueden cambiarse en las anotaciones.
     *
     * @return mapa con el texto {@code informacion} y el objeto {@code user}, que
     *         contiene {@code fecha}, {@code nombre}, {@code apellido}, {@code email}
     *         y {@code tiempo}
     */
    @GetMapping(path = "/user",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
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
     * Devuelve los datos de un usuario de ejemplo usando los records {@link InformacionDto}
     * y {@link UserDto} en lugar de mapas. Jackson serializa cada componente del record
     * como un campo del JSON o un elemento del XML, según la cabecera {@code Accept}.
     *
     * @return {@link InformacionDto} con el texto {@code informacion} y el
     *         {@link UserDto} anidado en {@code user}
     */
    @GetMapping(path = "/user-dto",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.OK)
    public InformacionDto userDto() {
        UserDto usuario = new UserDto(1L, "Didier", "Niño", "didier@example.com",
                "3001234567", "900123456-8", true, LocalDate.now(), LocalTime.now());
        return new InformacionDto("Información del usuario", usuario);
    }

    /**
     * Igual que {@link #userDto()}, pero envuelve la respuesta en un {@link ResponseEntity}.
     *
     * <p>Con {@code ResponseEntity} el código HTTP y el cuerpo se definen en el propio código
     * del método, por lo que no hace falta {@link ResponseStatus}.
     *
     * <p>El formato de la respuesta se negocia con la cabecera {@code Accept} del cliente:
     * {@code application/json} (por defecto) o {@code application/xml}. Por eso los tipos
     * admitidos se declaran en {@code produces} y no se fija el {@code Content-Type} en el
     * {@code ResponseEntity}.
     *
     * <p>Además añade la cabecera personalizada {@value #CABECERA_TOKEN} con un token JWT
     * de ejemplo en formato {@code Bearer <token>}.
     *
     * <p>Lee las cabeceras {@code name} y {@code Authorization} de la petición con
     * {@link RequestHeader} y las devuelve en el objeto {@code cabeceras} de la respuesta. Ambas
     * son opcionales: si el cliente no las envía, su valor es {@code null}.
     *
     * @param name          valor de la cabecera {@code name} de la petición
     * @param authorization valor de la cabecera {@code Authorization} de la petición
     * @return respuesta HTTP 200 con la cabecera {@value #CABECERA_TOKEN} y el
     *         {@link InformacionDto} en el cuerpo, en JSON o XML
     */
    @GetMapping(path = "/user-response-entity",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<InformacionDto> userResponseEntity(
            @RequestHeader(name = "name", required = false) String name,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        UserDto usuario = new UserDto(1L, "Didier", "Niño", "didier@example.com",
                "3001234567", "900123456-8", true, LocalDate.now(), LocalTime.now());
        CabecerasDto cabeceras = new CabecerasDto(name, authorization);
        InformacionDto respuesta = new InformacionDto("Información del usuario", usuario, cabeceras);
        return ResponseEntity.status(HttpStatus.OK)
                .header(CABECERA_TOKEN, "Bearer " + TOKEN_JWT_EJEMPLO)
                .body(respuesta);
    }

    /**
     * Saluda por el nombre recibido en el parámetro {@code name} de la URL (query string),
     * por ejemplo {@code /api/v1/hello?name=Didier}.
     *
     * <p>El parámetro es opcional: si no se envía, se usa {@code "Mundo"}.
     *
     * @param name nombre de la persona a saludar
     * @return mapa con los campos {@code mensaje}, {@code nombre} y {@code fecha}
     */
    @GetMapping(path = "/hello",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Map<String, Object> hello(@RequestParam(defaultValue = "Mundo") String name) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "¡Hola, " + name + "!");
        respuesta.put("nombre", name);
        respuesta.put("fecha", LocalDateTime.now());
        return respuesta;
    }

    /**
     * Recibe un producto en el cuerpo de la petición y lo devuelve en la respuesta.
     *
     * <p>{@link RequestBody} le indica a Spring que convierta el cuerpo de la petición (JSON o
     * XML, según la cabecera {@code Content-Type}) en un {@link ProductoDto}. La respuesta se
     * envía con el código {@code 201 Created}, el habitual cuando un {@code POST} crea un
     * recurso.
     *
     * <p>{@link Valid} hace que Spring compruebe las reglas de validación de
     * {@link ProductoDto} antes de ejecutar el método. Si alguna falla, el método no se ejecuta
     * y {@code GlobalExceptionHandler} responde {@code 400 Bad Request} con el detalle.
     *
     * @param producto producto recibido, con {@code nombre}, {@code precio} y {@code cantidad}
     * @return respuesta HTTP 201 con el producto recibido en el cuerpo, en JSON o XML
     */
    @PostMapping(path = "/productos",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<ProductoDto> handlePost(@Valid @RequestBody ProductoDto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }

    /**
     * Recibe un usuario en el cuerpo de la petición, lo valida y lo devuelve con la fecha y la
     * hora del registro.
     *
     * <p>{@link Valid} comprueba las reglas de {@link UserDto}: nombre de 3 a 18 caracteres,
     * apellido de 2 a 10, email con formato válido, teléfono de 10 dígitos y, si se envía, un
     * NIT con dígito de verificación correcto ({@code @NitValido}). Si alguna falla,
     * el método no se ejecuta y {@code GlobalExceptionHandler} responde
     * {@code 400 Bad Request} con el detalle de cada error.
     *
     * @param usuario usuario recibido en JSON o XML
     * @return respuesta HTTP 201 con el usuario recibido y {@code fecha} y {@code tiempo}
     *         del registro
     */
    @PostMapping(path = "/usuarios",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<UserDto> handlePostUsuario(@Valid @RequestBody UserDto usuario) {
        UserDto registrado = new UserDto(usuario.id(), usuario.nombre(), usuario.apellido(),
                usuario.email(), usuario.telefono(), usuario.nit(), usuario.activo(),
                LocalDate.now(), LocalTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(registrado);
    }
}
