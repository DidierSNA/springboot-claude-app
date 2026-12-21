# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Proyecto

Proyecto base de Spring Boot 4.2 (Java 21, Maven) para un curso de desarrollo con Spring Boot y Claude. Expone una API REST (`/api/v1/greeting`) con documentación OpenAPI, Actuator y DevTools. Ver `README.md` para endpoints y ejemplos de respuesta.

## Comandos

Usar siempre el wrapper `./mvnw` (no requiere Maven instalado).

```bash
./mvnw spring-boot:run                     # Ejecutar la app en http://localhost:8080 (DevTools: reinicio automático)
./mvnw test                                # Ejecutar todos los tests
./mvnw test -Dtest=ApplicationTests        # Ejecutar una clase de test
./mvnw test -Dtest=ApplicationTests#contextLoads   # Ejecutar un método de test
./mvnw clean package                       # Compilar y generar el JAR en target/
```

No hay linter ni formateador configurado.

## Arquitectura

Paquete raíz: `dev.didier.course.claude.springboot`. Arquitectura en capas; cada subpaquete tiene un `package-info.java` que documenta su propósito:

- `controller/` — controladores REST (`@RestController`, rutas bajo `/api/...`)
- `model/` — modelos y DTOs que expone o recibe la API
- `service/` — lógica de negocio
- `repository/` — acceso a datos
- `entity/` — entidades persistentes
- `exception/` — manejo global de excepciones (`GlobalExceptionHandler`, un `@RestControllerAdvice` que devuelve los errores en un formato común en español)
- `validation/` — validaciones personalizadas de Bean Validation (anotación + `ConstraintValidator`), por ejemplo `@NitValido` para el NIT de Colombia

`service`, `repository` y `entity` están vacíos por ahora; no hay base de datos configurada (no hay dependencia JPA en `pom.xml`).

Configuración en `src/main/resources/application.properties`: Swagger UI en `/swagger-ui.html`, OpenAPI en `/v3/api-docs`, Actuator expone solo `health` e `info`.

Los tests usan `@SpringBootTest`: `ApplicationTests` verifica que el contexto arranca e `IndexControllerTests` prueba los endpoints con `MockMvc` (`@AutoConfigureMockMvc`, sin levantar un servidor real).

## Convenciones

- Código de dominio, mensajes de la API, Javadoc, README y mensajes de commit en **español**.
- Para respuestas JSON simples, el autor prefiere devolver un `Map<String, Object>` (con `LinkedHashMap` para conservar el orden de los campos) en lugar de crear una clase DTO.
- Remoto: `origin` → `https://github.com/DidierSNA/springboot-claude-app.git`, rama `main`.

## Skills disponibles

Skills del proyecto en `.claude/skills/`:

- `greeting` (`.claude/skills/greeting/SKILL.md`) — saluda al usuario de forma amable con el día, la fecha y la hora actuales de Cucaita (Boyacá, Colombia), el clima en °C, un dato curioso al azar (no de programación) y algo interesante. La fecha y el clima los obtienen sus scripts `scripts/fecha.sh` y `scripts/clima.sh` (este último usa `wttr.in`).

## Reglas de activación de skills (Skill trigger rules)

- **`greeting`**: actívalo cuando el mensaje del usuario sea un saludo, por ejemplo:
  - "hola", "hola, ¿cómo estás?", "¿qué tal?", "saludos", "hey", "hello"
  - "buen día", "buenos días", "buenas tardes", "buenas noches"
  
  No lo actives cuando el saludo solo acompaña una petición de trabajo (por ejemplo, "hola, arregla el test"): en ese caso saluda en una línea y atiende la petición.
