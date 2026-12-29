# Etapas y siguientes pasos

## Etapa 1 — Caja, inventario y despiece (MVP)
App Android del mostrador + backend. Catálogo con fotos, stock por kg, compras, despiece con rendimiento y merma, venta por peso con báscula, ticket con logo, corte de caja, reporte del día, usuarios y roles, venta sin internet. Se instala en la sucursal principal con 2 tablets.

**Éxito:** el dueño cierra un día completo sin libreta, el stock cuadra y conoce el rendimiento real de una media res.

También en esta etapa: crear el logo y tomar las fotos de los cortes.

## Etapa 2 — Pedidos y tienda en línea
Pedidos a domicilio en la app, repartidor, página web con catálogo, registro de clientes, carrito, zona de entrega, pago contra entrega, márgenes, alertas de stock y reportes en el tiempo.

**Éxito:** entran pedidos reales desde la web y bajan las llamadas en hora pico.

## Etapa 3 — Completo
Pago en línea con Mercado Pago, mapa del repartidor, historial de pedidos, exportes.

## Siguientes pasos inmediatos

- [ ] Crear el repositorio en GitHub y subir esta documentación
- [x] Diseño del modelo de datos, despiece e inventario (`07-diseno-etapa1.md`)
- [x] Diseño de la API y del protocolo de sincronización (`08-api-sincronizacion.md`)
- [x] Decidir monolito modular vs microservicios y registrarlo en `03-decisiones.md` (D-08)
- [x] Esqueleto del backend: Spring Boot, PostgreSQL con Docker Compose, Flyway, primer test con Testcontainers
- [x] CI con GitHub Actions (build + tests): `.github/workflows/backend.yml`
- [ ] Esqueleto de la app Android
- [ ] Conseguir el manual de comunicación de una báscula candidata y comprar una para probar (después, la segunda)
- [ ] Comprar impresora térmica de 80 mm y probar impresión ESC/POS desde Android
- [ ] Logo y fotos de los cortes
