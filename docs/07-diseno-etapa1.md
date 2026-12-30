# Diseño de la etapa 1

Modelo de datos, reglas de inventario y despiece, y bases de la sincronización. Las decisiones de fondo están en `03-decisiones.md` (D-08 a D-16). La API detallada va en el siguiente documento.

## 1. Módulos del backend (D-08)

| Módulo | Qué contiene | Requerimientos |
| --- | --- | --- |
| `catalog` | Productos, precios, fotos, plantillas de despiece | RF-01, RF-02 |
| `inventory` | Compras, despieces, ajustes, conteos, movimientos, costo | RF-03 a RF-05, RF-07, RF-09 |
| `sales` | Ventas, líneas, pagos, cancelaciones, folios | RF-10 a RF-15 |
| `cash` | Turnos de caja y movimientos de efectivo | RF-16, RF-40 |
| `users` | Usuarios, roles, PIN, dispositivos | RF-43 |
| `sync` | Recibir lo que manda la tablet y enviarle cambios | RF-18, RNF-01 |

Regla: un módulo no lee las tablas de otro. Por ejemplo, `sales` no escribe en `inventory_movements`; publica el evento `SaleRecorded` y `inventory` crea el movimiento.

## 2. Convenciones del modelo

- Todos los IDs son UUID generados por quien crea el registro (la tablet o el servidor). Así un registro nacido sin internet ya tiene su ID definitivo.
- **Cantidad:** en gramos para productos por kg, en piezas para productos por pieza. La columna es `quantity` (`bigint`) y su unidad la da el producto.
- **Dinero** en centavos (`bigint`).
- **Fechas** en UTC (`timestamptz`); se muestran en hora de la Ciudad de México.
- **Los hechos no se editan ni se borran.** Una venta cancelada sigue existiendo con estado `CANCELLED`, y un error de inventario se corrige con otro movimiento. Esto hace la sincronización sencilla (casi todo es "agregar") y deja la auditoría completa.

## 3. Catálogo

### `products`
| Columna | Tipo | Nota |
| --- | --- | --- |
| `id` | uuid | |
| `name` | text | "Bola de puerco", "Costilla de res" |
| `animal` | text | `BEEF`, `PORK` |
| `sale_unit` | text | `KG` o `PIECE`. No cambia después de crear el producto (D-24) |
| `price_cents` | bigint | Por kg o por pieza |
| `sellable` | boolean | Una pierna entera puede estar en stock sin venderse en el mostrador |
| `photo_url`, `description` | text | Opcionales |
| `active` | boolean | Baja lógica (RF-01) |

### `product_price_changes`
`product_id`, `price_cents`, `changed_at`, `changed_by`. Historial de precios: la bitácora (RF-44) y el reparto de costo por valor (D-11, etapa 2) lo necesitan.

### `butchery_templates` y `butchery_template_outputs`
Una plantilla dice "de una pierna de puerco normalmente sale codillo, bola, pulpa…". Solo sugiere: al despiezar se puede quitar o agregar cualquier producto.

- `butchery_templates`: `id`, `name`, `input_product_id`.
- `butchery_template_outputs`: `template_id`, `product_id`, `sort_order`.

## 4. Inventario

### Libro de movimientos: `inventory_movements`
El stock de un producto es su **último conteo físico más los movimientos ocurridos después** (`occurred_at` posterior al conteo). Si nunca se ha contado, es la suma de todos sus movimientos. Ver D-21.

| Columna | Nota |
| --- | --- |
| `id` | uuid |
| `product_id` | |
| `type` | ver tabla abajo |
| `quantity` | Con signo: + entra, − sale |
| `value_cents` | Solo en entradas cuyo costo es un dato (compras). El costo de todo lo demás se calcula al consultar (D-21) |
| `occurred_at`, `user_id`, `device_id` | Cuándo, quién y desde dónde |
| `source_type`, `source_id` | Qué lo originó (compra, despiece, venta, ajuste) |

| `type` | Signo | Origen |
| --- | --- | --- |
| `PURCHASE` | + | Línea de compra |
| `BUTCHERY_INPUT` | − | Pieza que se despieza |
| `BUTCHERY_OUTPUT` | + | Pieza que sale del despiece |
| `SALE` | − | Línea de venta |
| `SALE_CANCELLED` | + | Cancelación de esa venta (revierte el movimiento) |
| `ADJUSTMENT` | ± | Ajuste con motivo: `WASTE`, `DAMAGED`, `FOUND`, `OTHER` (RF-05) |

El conteo físico no genera movimientos: es un punto de control (ver abajo).

La merma del despiece (hueso, grasa, sebo, piel) **no es un movimiento**: esa carne nunca entra al stock. Se calcula como entradas − salidas.

A esta escala, sumar movimientos con un índice por `product_id` es instantáneo. Si algún día hiciera falta, se agrega una tabla de stock actual mantenida por los mismos eventos.

### Compras: `purchases` y `purchase_lines`
- `purchases`: `id`, `supplier_name` (texto libre en la etapa 1), `purchased_at`, `user_id`, `notes`.
- `purchase_lines`: `id`, `purchase_id`, `product_id`, `quantity`, `cost_cents`.

Una media res, una costilla suelta o una bolsa de chicharrón usan la misma estructura (RF-04).

### Despiece: `butcheries`, `butchery_inputs`, `butchery_outputs` (D-10)
- `butcheries`: `id`, `template_id` (opcional), `started_at`, `closed_at`, `status` (`OPEN`, `CLOSED`), `user_id`, `notes`.
- `butchery_inputs`: `id`, `butchery_id`, `product_id`, `quantity`. Cada una genera un `BUTCHERY_INPUT`.
- `butchery_outputs`: `id`, `butchery_id`, `product_id`, `quantity`, `weight_source` (`SCALE`, `MANUAL`), `added_after_close`. Cada una genera un `BUTCHERY_OUTPUT`.

**Flujo en la tablet:**
1. En la tablet del mostrador, elegir la pieza (o una plantilla). Se pesa la entrada en la báscula conectada, o se toma el peso de la compra.
2. Despiezar como siempre.
3. Antes de guardar en el refrigerador: tocar el producto, ponerlo en la báscula; el peso se toma solo al estabilizarse.
4. Cerrar. Se muestran la merma y el rendimiento.

**Ejemplos:**
- Pierna de puerco → codillo, bola, pulpa, hueso de puerco; merma = resto.
- Joroba + falda → molida: dos entradas, una salida.

### Agregar una pieza que se olvidó, eligiendo de dónde sale
Si una pieza aparece en el refrigerador sin estar en el sistema, la pantalla "Agregar pieza" pide producto, peso y **origen**:

| Origen elegido | Qué se registra | Efecto en reportes |
| --- | --- | --- |
| De un despiece | Una salida nueva en ese despiece, con `added_after_close = true` | El rendimiento y la merma de ese despiece se recalculan |
| De una compra | Una línea nueva en esa compra | El costo promedio se recalcula |
| Sin origen | `ADJUSTMENT` con motivo `FOUND` | Solo cambia el stock |

Las tres opciones usan tablas que ya existen; no hace falta un mecanismo aparte. Agregar productos nuevos al catálogo (un corte que no existía) también se puede desde el despiece, con rol de dueño.

### Conteo físico: `stock_counts` y `stock_count_lines` (D-12)
- `stock_counts`: `id`, `counted_at`, `user_id`.
- `stock_count_lines`: `count_id`, `product_id`, `counted_quantity`.

Un conteo es un **punto de control** (D-21): a partir de su hora, el stock de ese producto parte de lo contado. La diferencia del conteo no se guarda; se calcula al consultar:

```
diferencia = contado − (conteo anterior + movimientos entre los dos conteos)
```

Así, si una venta hecha sin internet llega después del conteo pero ocurrió antes, cae antes del punto de control y no descuadra nada.

El conteo semanal atrapa la merma por secado y por recortes al cortar bisteces; esa merma es la diferencia negativa.

## 5. Costo y rendimiento (D-11, RF-09)

**Costo promedio ponderado:** cada entrada (+) con valor actualiza el costo por gramo del producto:

```
costo_promedio = valor_en_stock / cantidad_en_stock
```

Las salidas (venta, despiece, merma) se valúan al costo promedio vigente. Si el stock queda en cero o negativo, se usa el último costo conocido.

Este cálculo se hace **al consultar**, recorriendo los movimientos del producto en orden de `occurred_at` (D-21). No se guarda al recibir cada registro, porque un registro que llega tarde cambiaría el resultado.

**Un despiece:**
```
costo_entradas     = Σ (gramos de cada entrada × costo promedio de su producto)
kg_vendibles       = Σ gramos de salida / 1000
merma_g            = Σ gramos de entrada − Σ gramos de salida
rendimiento(corte) = gramos del corte / Σ gramos de entrada
merma_%            = merma_g / Σ gramos de entrada
costo_por_kg       = costo_entradas / kg_vendibles   ← RF-09
```

En la etapa 1, cada salida entra al stock con el mismo costo por kg (`costo_por_kg`). Así funciona el despiece en varios niveles: pierna → bola, y luego bola → molida toma el costo que ya trae la bola.

Toda esta lógica va en clases de dominio sin Spring, con tests unitarios.

## 6. Ventas

### `sales`
`id`, `folio` (`A-000123`), `device_id`, `device_sequence`, `user_id`, `sold_at`, `lines_total_cents`, `rounding_cents`, `total_cents`, `status` (`COMPLETED`, `CANCELLED`), `cancelled_at`, `cancelled_by`, `cancel_reason`.

Restricción única: (`device_id`, `device_sequence`).

### `sale_lines`
`id`, `sale_id`, `product_id`, `product_name` (copia), `quantity`, `unit_price_cents` (copia del precio al vender), `line_total_cents`, `weight_source` (`SCALE`, `MANUAL`), `note` ("en bistec", "delgado").

Se copian nombre y precio para que el ticket y los reportes no cambien si el producto cambia después.

```
line_total_cents  = redondear_al_centavo(gramos × precio_por_kg_cents / 1000)
lines_total_cents = Σ line_total_cents
total_cents       = redondear_al_peso(lines_total_cents)   // D-18, .50 o más sube
rounding_cents    = total_cents − lines_total_cents        // entre −49 y +50
```

Ejemplo: cecina $338.40 + bola $172.80 = $511.20 → redondeo −$0.20 → se cobra **$511.00**. Sin descuentos (D-17).

### `payments`
`id`, `sale_id`, `method` (`CASH`, `CARD`, `TRANSFER`), `amount_cents`, `cash_received_cents` (para el cambio), `reference` (opcional). Una venta puede tener más de un pago (parte efectivo, parte tarjeta).

### Cancelación (RF-15, D-15)
Marca la venta como `CANCELLED`, genera `SALE_CANCELLED` por cada línea y guarda quién autorizó con el PIN del dueño. No se borra nada.

## 7. Caja (D-14)

### `cash_shifts`
`id`, `opened_at`, `opened_by`, `opening_cash_cents`, `closed_at`, `closed_by`, `counted_cash_cents`, `notes`.

### `cash_movements`
`id`, `shift_id`, `type` (`WITHDRAWAL`, `DEPOSIT`), `category` (`SUPPLIER_PAYMENT`, `EXPENSE`, `OTHER`), `amount_cents`, `reason`, `purchase_id` (opcional), `user_id`, `occurred_at` (D-20).

Ejemplos: pagar el chicharrón que llegó (al registrar la compra se marca "pagada desde caja" y la salida se crea sola), o la comida de los empleados. Si no se registra, el corte no cuadra. El efectivo que se retira después del corte queda fuera del turno.

**Efectivo esperado al cerrar:**
```
fondo inicial
+ pagos en efectivo de ventas completadas entre apertura y cierre (de ambas tablets)
+ depósitos − retiros
```

Las ventas no guardan el turno: se asignan por hora. Así una tablet que estuvo sin internet cuando se abrió el turno igual cuadra.

## 8. Usuarios y dispositivos

- `users`: `id`, `name`, `role` (`OWNER`, `CASHIER`), `password_hash`, `pin_hash`, `active`.
- `devices`: `id`, `name`, `folio_prefix` (`A`, `B`), `last_sync_at`.

## 9. Sincronización (resumen; detalle en el documento de API)

- **Subida (tablet → servidor):** la tablet guarda todo en Room y en una cola local (outbox). Un proceso manda lotes a un endpoint de sincronización. El servidor inserta por UUID: si ya existe, lo ignora. Reenviar es seguro (idempotencia, RNF-01).
- **Bajada (servidor → tablet):** catálogo, precios, plantillas, usuarios (con hash de PIN) y stock. El servidor numera cada cambio con una secuencia (`change_seq`) y la tablet pide "lo que cambió después de N". Se usa una secuencia y no la hora para no depender de relojes de tablets mal sincronizados.
- **Conflictos:** casi no existen, porque los hechos solo se agregan. Lo único editable (productos, precios, usuarios) lo cambia solo el dueño; gana la última escritura recibida por el servidor.
- **Stock negativo:** una venta física siempre se acepta. Si deja stock negativo, el producto se marca para revisarlo en el siguiente conteo.

## 10. Preguntas abiertas

| Pregunta | Afecta a |
| --- | --- |
| (ninguna por ahora) | |
