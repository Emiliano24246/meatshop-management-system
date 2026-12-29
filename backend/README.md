# Backend de Rosita

API y reglas de negocio. Java 25, Spring Boot 4, PostgreSQL 18. Decisiones en `docs/03-decisiones.md` (D-08, D-22, D-23).

## Requisitos

- JDK 25 (por ejemplo, Eclipse Temurin).
- Docker en ejecución (base de datos local y tests).

Maven no hace falta: se usa el wrapper (`mvnw`).

## Comandos

| Qué | Comando |
| --- | --- |
| Compilar y correr todos los tests | `./mvnw verify` |
| Levantar la app (también levanta PostgreSQL con `compose.yaml`) | `./mvnw spring-boot:run` |
| Levantar la app con un PostgreSQL desechable (Testcontainers) | `./mvnw spring-boot:test-run` |

En Windows, `mvnw.cmd` en lugar de `./mvnw`.

Con la app arriba:

- Salud: <http://localhost:8080/actuator/health>
- Documentación de la API: <http://localhost:8080/swagger-ui.html>

## Estructura

Monolito modular (D-08): cada paquete directo bajo `mx.rosita` es un módulo (`catalog`, `inventory`, `sales`, `cash`, `users`, `sync`). `ModularityTests` falla si un módulo usa clases internas de otro.

Las migraciones de base de datos van en `src/main/resources/db/migration` (Flyway).
