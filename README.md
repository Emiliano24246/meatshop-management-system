# Rosita: sistema para Carnicería y Tocinería Rosita

[![Backend CI](https://github.com/Emiliano24246/meatshop-management-system/actions/workflows/backend.yml/badge.svg)](https://github.com/Emiliano24246/meatshop-management-system/actions/workflows/backend.yml)

Sistema de punto de venta, inventario con despiece y pedidos a domicilio para una carnicería real en un mercado de la Ciudad de México.

Lo distintivo: casi todo se vende **por peso**, y el sistema registra el **despiece de cada media res** para calcular rendimiento, merma y costo real por kilo vendible.

## Piezas

| Carpeta | Qué es | Tecnología | Etapa |
| --- | --- | --- | --- |
| `backend/` | API, reglas de negocio y base de datos | Java 25, Spring Boot 4, PostgreSQL 18 | 1 |
| `android/` | App del mostrador: cobro, báscula, ticket, inventario, despiece | Android nativo, Kotlin | 1 |
| `web/` | Tienda en línea y página pública de Rosita | Por definir | 2 |
| `docs/` | Visión, requerimientos, decisiones, hardware y arquitectura | Markdown | — |

## Documentación

1. [Visión](docs/01-vision.md)
2. [Requerimientos](docs/02-requerimientos.md)
3. [Decisiones tomadas](docs/03-decisiones.md)
4. [Hardware](docs/04-hardware.md)
5. [Arquitectura preliminar](docs/05-arquitectura-preliminar.md)
6. [Etapas y siguientes pasos](docs/06-etapas.md)
7. [Diseño de la etapa 1](docs/07-diseno-etapa1.md)
8. [API y sincronización](docs/08-api-sincronizacion.md)

## Estado

Fase de diseño. Requerimientos cerrados para la etapa 1; falta definir arquitectura detallada, modelo de datos y elegir la báscula.
