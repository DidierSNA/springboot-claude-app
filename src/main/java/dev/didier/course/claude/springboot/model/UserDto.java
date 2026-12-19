package dev.didier.course.claude.springboot.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Objeto de transferencia de datos (DTO) con la información de un usuario que expone la API.
 *
 * <p>Jackson lo convierte a JSON a partir de sus getters: cada {@code getX()} o
 * {@code isX()} produce un campo {@code x}, incluido el campo calculado
 * {@code nombreCompleto}.
 */
public class UserDto {

    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private boolean activo;
    private LocalDate fecha;
    private LocalTime tiempo;

    /**
     * Constructor vacío, necesario para que Jackson pueda crear la instancia al leer JSON.
     */
    public UserDto() {
    }

    /**
     * Crea un usuario con todos sus datos.
     *
     * @param id       identificador del usuario
     * @param nombre   nombre
     * @param apellido apellido
     * @param email    correo electrónico
     * @param telefono número de teléfono
     * @param activo   si la cuenta está activa
     * @param fecha    fecha de la consulta
     * @param tiempo   hora de la consulta
     */
    public UserDto(Long id, String nombre, String apellido, String email, String telefono,
            boolean activo, LocalDate fecha, LocalTime tiempo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
        this.activo = activo;
        this.fecha = fecha;
        this.tiempo = tiempo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getTiempo() {
        return tiempo;
    }

    public void setTiempo(LocalTime tiempo) {
        this.tiempo = tiempo;
    }

    /**
     * Devuelve el nombre y el apellido juntos. Al ser un getter, Jackson lo incluye en el
     * JSON como {@code nombreCompleto}, aunque no exista un atributo con ese nombre.
     *
     * @return nombre completo del usuario
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserDto otro)) {
            return false;
        }
        return Objects.equals(id, otro.id) && Objects.equals(email, otro.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "UserDto{id=" + id + ", nombre='" + nombre + "', apellido='" + apellido
                + "', email='" + email + "', telefono='" + telefono + "', activo=" + activo
                + ", fecha=" + fecha + ", tiempo=" + tiempo + "}";
    }
}
