# Arquitectura preliminar

Propuesta inicial para discutir. Nada aquí está decidido salvo lo que aparece en `03-decisiones.md`.

## Vista general

```
[App Android (mostrador)] --(HTTPS, sync)--> [Backend Spring Boot] --> [PostgreSQL]
        |                                             ^
   Room/SQLite local                                  |
   báscula USB / impresora BT          [Tienda web (E2)] [App repartidor (E2)]
```

## Temas a diseñar (siguiente paso)

### 1. Monolito modular vs microservicios
Para una carnicería, un **monolito modular** bien dividido (módulos: catálogo, inventario, ventas, pedidos, usuarios) funciona perfecto y es más barato de operar. Separar en microservicios se justifica como aprendizaje y por los puntos de abajo. Hay que decidir y poder defender el trade-off.

Propuesta: empezar con monolito modular con límites claros entre módulos y eventos internos, de forma que separar un módulo después sea posible.

### 2. Inventario como libro de movimientos
En lugar de guardar solo "stock actual", registrar cada movimiento:

| Tipo de movimiento | Efecto |
| --- | --- |
| `PURCHASE` | Entra una media res o pieza (peso, costo) |
| `BUTCHERY_OUT` | Sale la pieza que se despieza |
| `BUTCHERY_IN` | Entran los cortes resultantes |
| `WASTE` | Merma |
| `SALE` | Venta |
| `ADJUSTMENT` | Ajuste con motivo |

El stock es la suma de movimientos. Ventajas: auditoría completa, rendimiento calculable, y encaja con la sincronización sin internet (los movimientos se agregan, no se sobrescriben).

### 3. Modelo de despiece (borrador)
- `Purchase`: proveedor, fecha, tipo de pieza (media res, pierna…), peso en gramos, costo total en centavos.
- `Butchery`: referencia a la compra, fecha, quién lo hizo.
- `ButcheryLine`: producto (corte), gramos obtenidos.
- Merma = peso de entrada − suma de cortes.
- Rendimiento de un corte = gramos del corte / peso de entrada.
- Costo real por kg vendible = costo total / kg vendibles (pendiente: decidir si el costo se reparte igual o ponderado por precio de cada corte).

### 4. Sincronización sin internet (RNF-01)
- Cada venta y movimiento nace en la tablet con **UUID propio**.
- Se guardan en Room y en una cola de salida (patrón outbox local).
- Un endpoint de sincronización **idempotente** recibe lotes; reenviar el mismo UUID no duplica.
- El servidor es la fuente de verdad. Una venta física siempre se acepta aunque deje el stock negativo; ese caso se marca para revisión.
- Pendiente: cómo bajan a la tablet los cambios de catálogo y precios.

### 5. Consistencia del stock entre mostrador y web (RNF-03, etapa 2)
Reservas de stock al confirmar un pedido en línea, con expiración. Saga simple: reservar → preparar (peso real) → cobrar contra entrega; si se cancela, liberar.

### 6. Despliegue (por definir)
AWS con Terraform y CI/CD en GitHub Actions encaja con el plan de carrera. Debe ser barato (RNF-10).

## Conceptos de Sistemas Distribuidos que aparecen

| Problema real | Concepto |
| --- | --- |
| Mostrador y tienda venden del mismo inventario | Concurrencia, reservas, bloqueo optimista |
| Pedido en línea: reservar, preparar, cobrar; si falla, liberar | Saga con compensaciones |
| La caja vende sin internet y sincroniza después | Tolerancia a fallos, idempotencia |
| Una venta debe avisar a inventario y reportes | Eventos, Transactional Outbox |
| Saber qué pasó con un pedido | Logs correlacionados, trazas |
