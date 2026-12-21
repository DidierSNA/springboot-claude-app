package dev.didier.course.claude.springboot.model;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Objeto de transferencia de datos (DTO) inmutable con la información de un producto.
 *
 * <p>Jackson lo construye a partir del cuerpo de la petición (JSON o XML) usando el
 * constructor canónico del record, y lo serializa de nuevo en la respuesta.
 *
 * <p>Las anotaciones de Jakarta Bean Validation definen las reglas de cada campo. Se
 * comprueban cuando el parámetro del controlador lleva {@code @Valid}; si alguna no se cumple,
 * la petición responde {@code 400 Bad Request} con el detalle de cada error.
 *
 * @param nombre   nombre del producto; obligatorio, de 1 a 100 caracteres
 * @param precio   precio unitario; obligatorio, mayor que 0, con hasta 10 dígitos enteros y
 *                 2 decimales. Se usa {@link BigDecimal} para no perder precisión con decimales
 * @param cantidad unidades; obligatoria, entre 1 y 10 000
 */
public record ProductoDto(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre debe tener como máximo {max} caracteres")
        String nombre,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que 0")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite como máximo {integer} dígitos enteros y {fraction} decimales")
        BigDecimal precio,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser como mínimo {value}")
        @Max(value = 10_000, message = "La cantidad debe ser como máximo {value}")
        Integer cantidad) {
}
