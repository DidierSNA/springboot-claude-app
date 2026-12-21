# 1-spring-app

Proyecto base de Spring Boot creado como punto de partida para un curso de desarrollo con Spring Boot y Claude. Expone un endpoint REST de saludo que responde en formato JSON e incluye documentación OpenAPI, Actuator y DevTools.

## Tecnologías

- Java 21
- Spring Boot 4.2 (Web MVC)
- Jackson (JSON y XML con `jackson-dataformat-xml`)
- Jakarta Bean Validation (`spring-boot-starter-validation`)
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
├── entity/            # Entidades persistentes
└── exception/         # Manejo global de excepciones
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

La respuesta incluye además la cabecera personalizada `X-Token` con un token JWT de ejemplo en formato *Bearer*. Es un valor fijo para el curso: no se genera ni se valida. Se puede ver con `curl -i`:

```bash
curl -i http://localhost:8080/api/v1/user-response-entity
```

```
HTTP/1.1 200
X-Token: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwibm9tYnJlIjoiRGlkaWVyIiwiZW1haWwiOiJkaWRpZXJAZXhhbXBsZS5jb20iLCJpYXQiOjE3NjYxMDI0MDB9.3iPj0s8z70-TSOObz81iR7mK_Lz8eKOJwNGpxoWpnIE
Content-Type: application/json
...
```

También lee las cabeceras `name` y `Authorization` de la petición (con `@RequestHeader`, ambas opcionales) y las devuelve en el objeto `cabeceras` de la respuesta. Si no se envían, sus valores son `null`:

```bash
curl -H "name: Didier" -H "Authorization: Bearer mi-token" http://localhost:8080/api/v1/user-response-entity
```

```json
{
  "informacion": "Información del usuario",
  "user": { "id": 1, "nombre": "Didier", "...": "..." },
  "cabeceras": {
    "name": "Didier",
    "authorization": "Bearer mi-token"
  }
}
```

El objeto `cabeceras` solo aparece en este endpoint: `/api/v1/user-dto` usa el mismo `InformacionDto`, pero sin cabeceras, y el campo se omite.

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
  <cabeceras>
    <name>Didier</name>
    <authorization>Bearer mi-token</authorization>
  </cabeceras>
</InformacionDto>
```

### `GET /api/v1/hello?name={nombre}`

Saluda por el nombre recibido en el parámetro `name` de la URL (query string), leído con `@RequestParam`. Si no se envía, usa `Mundo`. La respuesta se construye con un `Map`:

```bash
curl "http://localhost:8080/api/v1/hello?name=Didier"
```

```json
{
  "mensaje": "¡Hola, Didier!",
  "nombre": "Didier",
  "fecha": "2026-12-19T10:30:00.123456"
}
```

### `POST /api/v1/productos`

Recibe un producto en el cuerpo de la petición (`@RequestBody`), lo convierte en un `ProductoDto` (record con `nombre`, `precio` y `cantidad`) y lo devuelve en un `ResponseEntity` con el código **201 Created**. Acepta y responde JSON o XML según las cabeceras `Content-Type` y `Accept`:

```bash
curl -X POST http://localhost:8080/api/v1/productos \
     -H "Content-Type: application/json" \
     -d '{"nombre": "Teclado", "precio": 149900.50, "cantidad": 3}'
```

```json
{
  "nombre": "Teclado",
  "precio": 149900.50,
  "cantidad": 3
}
```

El producto se valida con Jakarta Bean Validation (`@Valid` en el parámetro y anotaciones en el record `ProductoDto`):

| Campo | Reglas |
|---|---|
| `nombre` | Obligatorio, no vacío, máximo 100 caracteres |
| `precio` | Obligatorio, mayor que 0, hasta 10 dígitos enteros y 2 decimales |
| `cantidad` | Obligatoria, número entero entre 1 y 10 000 |

Si los datos no son válidos, responde **400 Bad Request** con el detalle de cada error: el campo, el valor recibido y el mensaje. Por ejemplo, con `{"nombre": "", "precio": -5, "cantidad": 0}`:

```json
{
  "fecha": "2026-12-21T09:49:00.936913",
  "estado": 400,
  "error": "Los datos enviados no son válidos",
  "ruta": "/api/v1/productos",
  "errores": [
    { "campo": "cantidad", "valorRecibido": 0,  "mensaje": "La cantidad debe ser como mínimo 1" },
    { "campo": "nombre",   "valorRecibido": "", "mensaje": "El nombre es obligatorio" },
    { "campo": "precio",   "valorRecibido": -5, "mensaje": "El precio debe ser mayor que 0" }
  ]
}
```

Si un campo trae un valor de otro tipo, el mensaje indica qué tipo se esperaba y qué se recibió, por ejemplo `"El campo 'precio' debe ser de tipo número decimal, pero se recibió 'abc'"`. Los decimales en campos enteros (`"cantidad": 3.5`) también se rechazan, gracias a `spring.jackson.deserialization.accept-float-as-int=false` en `application.properties`.

## Manejo de errores

`GlobalExceptionHandler` (paquete `exception`) es un `@RestControllerAdvice` que extiende `ResponseEntityExceptionHandler` y aplica a todos los controladores. Todas las respuestas de error tienen el formato anterior (`fecha`, `estado`, `error`, `ruta` y `errores`), con mensajes en español:

| Situación | Código | Ejemplo de mensaje |
|---|---|---|
| Datos que no cumplen las validaciones | 400 | `El precio debe ser mayor que 0` |
| Campo con un valor de otro tipo | 400 | `El campo 'cantidad' debe ser de tipo número entero, pero se recibió 'tres'` |
| Cuerpo vacío o mal formado | 400 | `Revisa que el cuerpo sea un JSON o XML válido` |
| Método HTTP no admitido en la ruta | 405 | `El método 'GET' no está permitido en esta ruta. Métodos admitidos: POST` |
| `Content-Type` no admitido | 415 | `El tipo de contenido 'text/plain' no está admitido. Tipos admitidos: application/json, application/xml` |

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
