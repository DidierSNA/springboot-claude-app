# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Proyecto

Proyecto base de Spring Boot 4.2 (Java 21, Maven) para un curso de desarrollo con Spring Boot y Claude. Expone una API REST (`/api/hello`) con documentación OpenAPI, Actuator y DevTools. Ver `README.md` para endpoints y ejemplos de respuesta.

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

`service`, `repository` y `entity` están vacíos por ahora; no hay base de datos configurada (no hay dependencia JPA en `pom.xml`).

Configuración en `src/main/resources/application.properties`: Swagger UI en `/swagger-ui.html`, OpenAPI en `/v3/api-docs`, Actuator expone solo `health` e `info`.

Los tests usan `@SpringBootTest`; el único test actual (`ApplicationTests`) solo verifica que el contexto arranca.

## Convenciones

- Código de dominio, mensajes de la API, Javadoc, README y mensajes de commit en **español**.
- Para respuestas JSON simples, el autor prefiere devolver un `Map<String, Object>` (con `LinkedHashMap` para conservar el orden de los campos) en lugar de crear una clase DTO.
- Remoto: `origin` → `https://github.com/DidierSNA/springboot-claude-app.git`, rama `main`.
