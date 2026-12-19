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

### `GET /api/hello`

Devuelve un saludo junto con la fecha y hora actuales. El controlador construye la respuesta con un `Map<String, Object>` (un `LinkedHashMap`, para conservar el orden de los campos) que Spring convierte automáticamente a JSON:

```json
{
  "mensaje": "Hola desde Spring Boot!",
  "fecha": "2026-12-18T10:30:00.123456"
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
