# Contexto para Claude

## Quién soy y por qué existe este proyecto

Soy Emiliano (Roman Salgado), estudiante de últimos semestres de Ingeniería en Computación en la FI UNAM. Mi perfil es backend y cloud (Java/Spring Boot, sistemas distribuidos, AWS, PostgreSQL, CCNA).

Este sistema es para la carnicería de mi papá, **Carnicería y Tocinería Rosita**. Tiene dos objetivos:

1. Que mi papá lo use de verdad en el mostrador.
2. Que sea mi proyecto estrella para el CV y entrevistas de backend/cloud.

Cuando choquen, gana que funcione en la carnicería.

## Cómo quiero trabajar contigo

- **Quiero entender todo lo que construimos.** Antes de escribir código no trivial, explica brevemente el enfoque y por qué. Tengo que poder defender cada decisión en una entrevista.
- **Una etapa a la vez.** Ahora solo la etapa 1 (MVP). No adelantes trabajo de la etapa 2 o 3.
- **Pregunta antes de** agregar dependencias nuevas, cambiar decisiones de `docs/03-decisiones.md` o tocar el modelo de datos ya acordado.
- **Tests siempre.** Lógica de negocio con tests unitarios; endpoints con tests de integración (Testcontainers para PostgreSQL).
- Dedico unas **10 horas por semana**: prefiere avances pequeños y terminados a avances grandes a medias.

## Convenciones

- Documentación en español. Código (nombres de clases, variables, endpoints, tablas) en inglés.
- Commits con Conventional Commits: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`.
- **Dinero en centavos** (`long`), nunca `double`. **Peso en gramos** (`int`/`long`). Se convierten solo al mostrar.
- IDs como **UUID generados en el cliente** cuando el registro puede nacer sin conexión (ventas, movimientos).
- Cada decisión importante nueva se agrega a `docs/03-decisiones.md`.

## Dónde está todo

- Qué hace el sistema: `docs/02-requerimientos.md` (requerimientos con ID, p. ej. RF-07).
- Por qué es así: `docs/03-decisiones.md`.
- Equipo físico (báscula, impresora, tablets): `docs/04-hardware.md`.
- Propuesta de arquitectura y temas abiertos: `docs/05-arquitectura-preliminar.md`.
- Qué sigue: `docs/06-etapas.md`.

## Siguiente paso

Diseño detallado de la etapa 1: modelo de datos (sobre todo despiece e inventario), API del backend y estrategia de sincronización sin internet. Después, el esqueleto del backend.
