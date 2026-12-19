# 1-spring-app

Proyecto base de Spring Boot creado como punto de partida para un curso de desarrollo con Spring Boot y Claude. Expone un endpoint REST de saludo que responde en formato JSON e incluye documentación OpenAPI, Actuator y DevTools.

## Tecnologías

- Java 21
- Spring Boot 4.2 (Web MVC)
- Springdoc OpenAPI (Swagger UI)
- Spring Boot Actuator
- Spring Boot DevTools
- Maven (con wrapper `mvnw`)

## Estructura

```
src/main/java/dev/didier/course/claude/springboot/
├── Application.java   # Clase principal
├── controller/        # Controladores REST
├── model/             # Modelos y DTOs de la API
├── service/           # Lógica de negocio
├── repository/        # Acceso a datos
└── entity/            # Entidades persistentes
```

## Ejecutar

```bash
./mvnw spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

## Endpoints

### `GET /api/v1/greeting`

Devuelve un saludo junto con la fecha y hora actuales. El controlador `IndexController` (mapeado en `/api/v1`) construye la respuesta con un `Map<String, Object>` (un `LinkedHashMap`, para conservar el orden de los campos) que Spring convierte automáticamente a JSON:

```json
{
  "mensaje": "Hola desde Spring Boot!",
  "fecha": "2026-12-18T10:30:00.123456"
}
```

### `GET /api/v1/user`

Devuelve un texto descriptivo en `informacion` y, anidados en `user`, los datos de un usuario de ejemplo con la fecha y la hora actuales. El tipo de contenido (`produces = application/json`) y el código de respuesta (`@ResponseStatus(HttpStatus.OK)`) están declarados en las anotaciones del método y se pueden modificar allí:

```json
{
  "informacion": "Información del usuario",
  "user": {
    "fecha": "2026-12-19",
    "nombre": "Didier",
    "apellido": "Niño",
    "email": "didier@example.com",
    "tiempo": "09:15:42.123456"
  }
}
```

### `GET /api/v1/user-dto`

Igual que `/api/v1/user`, pero la respuesta es un `InformacionDto` (record con `informacion` y `user`) y el objeto `user` es una instancia de `UserDto` (paquete `model`), un objeto de transferencia de datos inmutable definido como `record`. Jackson convierte cada componente del record en un campo del JSON. El campo `nombreCompleto` no es un componente: lo produce el método `nombreCompleto()`, anotado con `@JsonProperty`.

```json
{
  "informacion": "Información del usuario",
  "user": {
    "id": 1,
    "nombre": "Didier",
    "apellido": "Niño",
    "email": "didier@example.com",
    "telefono": "+57 300 123 4567",
    "activo": true,
    "fecha": "2026-12-19",
    "tiempo": "09:15:42.123456",
    "nombreCompleto": "Didier Niño"
  }
}
```

### Otros

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI (JSON): `http://localhost:8080/v3/api-docs`
- Health check: `http://localhost:8080/actuator/health`
- Info: `http://localhost:8080/actuator/info`

## Tests

```bash
./mvnw test
```

Las pruebas de integración de los controladores (`IndexControllerTests`) arrancan el contexto completo con `@SpringBootTest` y simulan las peticiones HTTP con `MockMvc`, sin abrir un puerto real.
