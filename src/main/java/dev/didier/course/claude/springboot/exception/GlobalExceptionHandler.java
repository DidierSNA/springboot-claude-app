package dev.didier.course.claude.springboot.exception;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

/**
 * Manejador global de excepciones de la API.
 *
 * <p>{@link RestControllerAdvice} hace que Spring lo aplique a todos los controladores.
 * Extiende {@link ResponseEntityExceptionHandler}, que ya resuelve las excepciones estándar de
 * Spring MVC (405, 406, 415…), y sobrescribe dos de ellas para devolver un cuerpo con el
 * detalle de cada error:
 *
 * <ul>
 *   <li>{@link MethodArgumentNotValidException}: el cuerpo se leyó bien, pero no cumple las
 *       reglas de validación (por ejemplo, un precio negativo).</li>
 *   <li>{@link HttpMessageNotReadableException}: el cuerpo no se pudo leer, porque está mal
 *       formado o porque un campo trae un valor de otro tipo (por ejemplo, texto en lugar de
 *       un número).</li>
 * </ul>
 *
 * <p>Ambas responden {@code 400 Bad Request}. El resto de excepciones estándar (método no
 * permitido, tipo de contenido no admitido, parámetro faltante o de otro tipo…) pasan por
 * {@link #handleExceptionInternal}, que las convierte al mismo formato con un mensaje en
 * español que indica qué se esperaba y qué se recibió.
 *
 * <p>Todas las respuestas de error son un mapa con {@code fecha}, {@code estado},
 * {@code error}, {@code ruta} y la lista {@code errores}, donde cada error indica el
 * {@code campo}, el {@code valorRecibido} y el {@code mensaje}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Responde cuando un {@code @RequestBody} anotado con {@code @Valid} no cumple sus reglas
     * de validación. Devuelve un error por cada regla incumplida.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, Object>> errores = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField)
                        .thenComparing(error -> String.valueOf(error.getDefaultMessage())))
                .map(error -> error(error.getField(), error.getRejectedValue(),
                        error.getDefaultMessage()))
                .toList();

        return respuesta(HttpStatus.BAD_REQUEST, headers, "Los datos enviados no son válidos",
                errores, request);
    }

    /**
     * Responde cuando el cuerpo de la petición no se puede convertir en el objeto esperado.
     * Si la causa es un campo con un valor de otro tipo, indica qué tipo se esperaba y qué
     * valor se recibió.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Throwable causa = ex.getMostSpecificCause();

        if (causa instanceof InvalidFormatException formato) {
            String campo = campo(formato);
            String mensaje = "El campo '%s' debe ser de tipo %s, pero se recibió '%s'"
                    .formatted(campo, tipo(formato.getTargetType()), formato.getValue());
            return respuesta(HttpStatus.BAD_REQUEST, headers, "Los datos enviados no son válidos",
                    List.of(error(campo, formato.getValue(), mensaje)), request);
        }

        if (causa instanceof MismatchedInputException entrada && !entrada.getPath().isEmpty()) {
            String campo = campo(entrada);
            String mensaje = "El campo '%s' debe ser de tipo %s, pero se recibió un valor de otro tipo"
                    .formatted(campo, tipo(entrada.getTargetType()));
            return respuesta(HttpStatus.BAD_REQUEST, headers, "Los datos enviados no son válidos",
                    List.of(error(campo, null, mensaje)), request);
        }

        return respuesta(HttpStatus.BAD_REQUEST, headers,
                "El cuerpo de la petición está vacío o mal formado",
                List.of(error(null, null, "Revisa que el cuerpo sea un JSON o XML válido")), request);
    }

    /**
     * Punto común por el que pasan las demás excepciones estándar de Spring MVC. Conserva el
     * código HTTP y las cabeceras que calculó Spring (por ejemplo {@code Allow} en un 405) y
     * reemplaza el cuerpo por el formato de errores de la API.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        String mensaje = switch (ex) {
            case HttpRequestMethodNotSupportedException metodo ->
                    "El método '%s' no está permitido en esta ruta. Métodos admitidos: %s"
                            .formatted(metodo.getMethod(), metodo.getSupportedHttpMethods().stream()
                                    .map(Object::toString).sorted()
                                    .collect(Collectors.joining(", ")));
            case HttpMediaTypeNotSupportedException tipoContenido ->
                    "El tipo de contenido '%s' no está admitido. Tipos admitidos: %s"
                            .formatted(tipoContenido.getContentType(),
                                    MediaType.toString(tipoContenido.getSupportedMediaTypes()));
            case HttpMediaTypeNotAcceptableException formato ->
                    "No se puede responder en el formato solicitado. Formatos disponibles: %s"
                            .formatted(MediaType.toString(formato.getSupportedMediaTypes()));
            case MissingServletRequestParameterException parametro ->
                    "Falta el parámetro obligatorio '%s' de tipo %s"
                            .formatted(parametro.getParameterName(), parametro.getParameterType());
            case TypeMismatchException tipo ->
                    "El parámetro '%s' debe ser de tipo %s, pero se recibió '%s'"
                            .formatted(tipo.getPropertyName(), tipo(tipo.getRequiredType()),
                                    tipo.getValue());
            default -> body instanceof ProblemDetail detalle && detalle.getDetail() != null
                    ? detalle.getDetail()
                    : ex.getMessage();
        };

        String campo = ex instanceof TypeMismatchException tipo ? tipo.getPropertyName()
                : ex instanceof MissingServletRequestParameterException parametro
                        ? parametro.getParameterName() : null;
        Object valorRecibido = ex instanceof TypeMismatchException tipo ? tipo.getValue() : null;

        return respuesta(statusCode, headers, descripcion(statusCode),
                List.of(error(campo, valorRecibido, mensaje)), request);
    }

    /** Construye la ruta del campo con error, por ejemplo {@code precio} o {@code items[0].nombre}. */
    private static String campo(JacksonException ex) {
        return ex.getPath().stream()
                .map(ref -> ref.getPropertyName() != null ? ref.getPropertyName() : "[" + ref.getIndex() + "]")
                .collect(Collectors.joining("."))
                .replace(".[", "[");
    }

    /** Descripción en español de los códigos de error más habituales. */
    private static String descripcion(HttpStatusCode estado) {
        return switch (estado.value()) {
            case 400 -> "Petición incorrecta";
            case 404 -> "Recurso no encontrado";
            case 405 -> "Método no permitido";
            case 406 -> "Formato de respuesta no aceptable";
            case 415 -> "Tipo de contenido no admitido";
            case 500 -> "Error interno del servidor";
            default -> {
                HttpStatus conocido = HttpStatus.resolve(estado.value());
                yield conocido != null ? conocido.getReasonPhrase() : "Error";
            }
        };
    }

    /** Traduce un tipo de Java a un nombre comprensible para quien consume la API. */
    private static String tipo(Class<?> clase) {
        if (clase == null) {
            return "desconocido";
        }
        if (clase == BigDecimal.class || clase == Double.class || clase == double.class
                || clase == Float.class || clase == float.class) {
            return "número decimal";
        }
        if (clase == Integer.class || clase == int.class || clase == Long.class || clase == long.class
                || clase == Short.class || clase == short.class || clase == BigInteger.class) {
            return "número entero";
        }
        if (clase == Boolean.class || clase == boolean.class) {
            return "booleano (true o false)";
        }
        if (clase == String.class) {
            return "texto";
        }
        return clase.getSimpleName();
    }

    private static Map<String, Object> error(String campo, Object valorRecibido, String mensaje) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("campo", campo);
        error.put("valorRecibido", valorRecibido);
        error.put("mensaje", mensaje);
        return error;
    }

    private static ResponseEntity<Object> respuesta(HttpStatusCode estado, HttpHeaders headers,
            String descripcion, List<Map<String, Object>> errores, WebRequest request) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", LocalDateTime.now());
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", descripcion);
        cuerpo.put("ruta", ((ServletWebRequest) request).getRequest().getRequestURI());
        cuerpo.put("errores", errores);
        return ResponseEntity.status(estado).headers(headers).body(cuerpo);
    }
}
