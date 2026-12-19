# 1-spring-app

Proyecto base de Spring Boot creado como punto de partida para un curso de desarrollo con Spring Boot y Claude. Expone un endpoint REST de saludo que responde en formato JSON e incluye documentación OpenAPI, Actuator y DevTools.

## Tecnologías

- Java 21
- Spring Boot 4.2 (Web MVC)
- Jackson (JSON y XML con `jackson-dataformat-xml`)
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

Todos los endpoints responden en **JSON o XML** según la cabecera `Accept` (negociación de contenido): cada uno declara `produces = { application/json, application/xml }` y el soporte de XML lo aporta la dependencia `jackson-dataformat-xml`. Sin cabecera `Accept` (o con `*/*`) responden en JSON; con cualquier otro tipo (por ejemplo `text/plain`) responden **406 Not Acceptable**.

```bash
curl http://localhost:8080/api/v1/greeting                                # JSON (por defecto)
curl -H "Accept: application/json" http://localhost:8080/api/v1/greeting  # JSON
curl -H "Accept: application/xml"  http://localhost:8080/api/v1/greeting  # XML
```

Los ejemplos de cada endpoint se muestran en JSON.

### `GET /api/v1/greeting`

Devuelve un saludo junto con la fecha y hora actuales. El controlador `IndexController` (mapeado en `/api/v1`) construye la respuesta con un `Map<String, Object>` (un `LinkedHashMap`, para conservar el orden de los campos) que Spring convierte automáticamente a JSON:

```json
{
  "mensaje": "Hola desde Spring Boot!",
  "fecha": "2026-12-18T10:30:00.123456"
}
```

### `GET /api/v1/user`

Devuelve un texto descriptivo en `informacion` y, anidados en `user`, los datos de un usuario de ejemplo con la fecha y la hora actuales. Los tipos de contenido (`produces`) y el código de respuesta (`@ResponseStatus(HttpStatus.OK)`) están declarados en las anotaciones del método y se pueden modificar allí:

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

### `GET /api/v1/user-response-entity`

Devuelve la misma información que `/api/v1/user-dto`, pero el método retorna un `ResponseEntity<InformacionDto>`: el código de estado y el cuerpo se construyen en el código (`ResponseEntity.status(HttpStatus.OK).body(...)`) en lugar de declararse con `@ResponseStatus`.

Así se ve su respuesta en XML (`Accept: application/xml`):

```xml
<InformacionDto>
  <informacion>Información del usuario</informacion>
  <user>
    <id>1</id>
    <nombre>Didier</nombre>
    <apellido>Niño</apellido>
    <email>didier@example.com</email>
    <telefono>+57 300 123 4567</telefono>
    <activo>true</activo>
    <fecha>2026-12-19</fecha>
    <tiempo>09:15:42.123456</tiempo>
    <nombreCompleto>Didier Niño</nombreCompleto>
  </user>
</InformacionDto>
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
