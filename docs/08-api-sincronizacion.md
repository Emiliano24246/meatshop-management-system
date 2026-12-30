# API y sincronización (etapa 1)

Cómo se comunican las tablets con el backend. Se apoya en el modelo de `07-diseno-etapa1.md` y en las decisiones D-08 (monolito modular) y D-13 (local-first).

## 1. Principios

1. **Un solo camino de escritura.** Todo lo que se registra en la tablet (ventas, compras, despieces, ajustes, caja, cambios al catálogo) se guarda primero en Room y llega al servidor por el mismo endpoint de sincronización. No existe un endpoint REST distinto para cada cosa que funcione solo con internet.
2. **REST solo para leer**, más unas pocas acciones de administración que requieren internet (usuarios, registrar tablets, subir fotos).
3. **Idempotencia por UUID.** Cada registro trae su ID; recibirlo dos veces no tiene efecto.
4. **Un hecho físico nunca se rechaza por reglas de negocio.** Una venta que deja el stock negativo o cuyos totales no cuadran se guarda y se marca para revisión. Solo se rechaza lo que no se puede guardar (datos mal formados, referencias que no existen, permisos).
5. **Lo derivado se calcula por fecha del hecho, no por orden de llegada.** Una tablet sin internet entrega sus registros tarde; stock, costos y diferencias de conteo se calculan ordenando por `occurred_at`. Ver sección 8.

Convenciones: prefijo `/api/v1`, JSON, fechas ISO-8601 en UTC, dinero en centavos y cantidades en gramos o piezas (D-07). Los errores usan Problem Details (RFC 9457), que Spring soporta de forma nativa.

## 2. Autenticación

Hay dos tipos de credencial:

| Credencial | Quién la usa | Para qué |
| --- | --- | --- |
| **Token de dispositivo** | Cada tablet | Sincronizar y leer. Larga duración, revocable |
| **Sesión de dueño** (JWT corto, 15 min) | El dueño, con usuario y contraseña | Administración: registrar tablets, gestionar usuarios |

**Ninguna de las dos bloquea la venta.** El token de dispositivo no caduca; los 15 minutos son solo para administración, que se hace rara vez (registrar una tablet, dar de alta un usuario). Si caducan a la mitad, el dueño vuelve a poner su contraseña.

**Registro de una tablet (una sola vez, con internet):**
1. El dueño inicia sesión en la tablet nueva con usuario y contraseña → `POST /api/v1/auth/login` → JWT.
2. `POST /api/v1/devices` con el nombre ("Mostrador izquierdo"). El servidor responde con el `deviceId`, la letra del folio (`A`) con su último consecutivo, y un **token de dispositivo** aleatorio.
3. La tablet guarda el token cifrado (Android Keystore). El servidor guarda solo su hash.

Si roban una tablet, el dueño la revoca (`DELETE /api/v1/devices/{id}`) y su token deja de servir.

**Quién está usando la tablet:** en el mostrador se elige el usuario y se teclea su PIN, que se valida localmente (funciona sin internet). El usuario activo no se cierra solo: queda hasta que alguien toque "cambiar usuario". Las acciones delicadas (cancelar una venta) piden el PIN del dueño cada vez. Cada registro lleva el `userId`; el servidor confía en él porque viene de un dispositivo autenticado, y verifica el rol cuando la acción lo requiere (por ejemplo, solo el dueño autoriza cancelaciones).

> Límite conocido: el hash de un PIN de 4–6 dígitos que vive en la tablet se puede romper por fuerza bruta si alguien extrae la base de datos. Protege contra uso casual, no contra un atacante con la tablet en la mano. Es aceptable aquí: las tablets están fijas en el mostrador y se pueden revocar.

## 3. Subida: `POST /api/v1/sync/push`

La tablet envía, en el orden en que se crearon, los registros pendientes de su outbox.

```json
{
  "batchId": "3f1c…",
  "records": [
    {
      "id": "8a2e…",
      "type": "SALE_RECORDED",
      "occurredAt": "2026-12-19T17:42:10Z",
      "userId": "b71d…",
      "payload": { "…": "según el tipo" }
    }
  ]
}
```

El `deviceId` no viaja en el cuerpo: sale del token. Máximo 100 registros por lote.

**Respuesta (`200`), un resultado por registro:**

```json
{
  "results": [
    { "id": "8a2e…", "status": "ACCEPTED" },
    { "id": "9c40…", "status": "DUPLICATE" },
    { "id": "a113…", "status": "REJECTED", "code": "UNKNOWN_REFERENCE", "detail": "productId 5e… no existe" }
  ],
  "serverTime": "2026-12-19T17:42:11Z"
}
```

| Estado | Significado | Qué hace la tablet |
| --- | --- | --- |
| `ACCEPTED` | Guardado | Lo marca como enviado |
| `DUPLICATE` | Ya se había recibido antes (reintento) | Lo marca como enviado: para la tablet es un éxito |
| `REJECTED` | No se puede guardar | Lo aparta de la cola y avisa al dueño; no bloquea los demás |

Códigos de rechazo: `INVALID_PAYLOAD`, `UNKNOWN_REFERENCE`, `FORBIDDEN_ROLE`, `DEVICE_MISMATCH` (por ejemplo, un folio con la letra de otra tablet). Un rechazo indica un error de programación, no una situación normal.

Si un registro depende de otro rechazado (la cancelación de una venta rechazada), también se rechaza.

`401` si el token no es válido; `400` solo si el sobre completo está mal formado.

### Tipos de registro de la etapa 1

| Tipo | Contenido | Módulo | Rol |
| --- | --- | --- | --- |
| `SALE_RECORDED` | Venta completa: líneas, pagos, folio | `sales` | Cualquiera |
| `SALE_CANCELLED` | `saleId`, `authorizedBy`, motivo | `sales` | Autoriza dueño |
| `PURCHASE_RECORDED` | Compra con líneas; `paidFromCash` | `inventory` | Dueño |
| `PURCHASE_LINE_ADDED` | Línea olvidada en una compra existente | `inventory` | Dueño |
| `BUTCHERY_RECORDED` | Despiece cerrado: entradas y salidas | `inventory` | Cualquiera |
| `BUTCHERY_OUTPUT_ADDED` | Pieza olvidada de un despiece ya cerrado | `inventory` | Cualquiera |
| `STOCK_ADJUSTED` | Producto, cantidad ±, motivo | `inventory` | Dueño |
| `STOCK_COUNTED` | Conteo físico: producto y cantidad contada | `inventory` | Cualquiera |
| `CASH_SHIFT_OPENED` | Fondo inicial | `cash` | Cualquiera |
| `CASH_MOVEMENT_RECORDED` | Salida o entrada de efectivo con categoría | `cash` | Cualquiera |
| `CASH_SHIFT_CLOSED` | Efectivo contado | `cash` | Cualquiera |
| `PRODUCT_SAVED` | Producto completo (alta o edición) | `catalog` | Dueño |
| `BUTCHERY_TEMPLATE_SAVED` | Plantilla completa | `catalog` | Dueño |

Un despiece abierto vive solo en la tablet; se envía al cerrarlo. Así el servidor nunca ve despieces a medias.

Ejemplo de `SALE_RECORDED`:

```json
{
  "folio": "A-000123",
  "deviceSequence": 123,
  "lines": [
    { "id": "…", "productId": "…", "quantity": 1080, "unitPriceCents": 16000,
      "lineTotalCents": 17280, "weightSource": "SCALE", "note": "en bistec" }
  ],
  "linesTotalCents": 17280,
  "roundingCents": 20,
  "totalCents": 17300,
  "payments": [
    { "id": "…", "method": "CASH", "amountCents": 17300, "cashReceivedCents": 20000 }
  ]
}
```

El servidor recalcula los importes. Si no coinciden, guarda lo que mandó la tablet (es lo que se cobró) y marca la venta para revisión.

### Cómo se procesa en el servidor (patrón inbox)

Cada registro se procesa en su propia transacción:

1. Insertar en `sync_inbox` (`id`, `device_id`, `type`, `payload` jsonb, `occurred_at`, `received_at`, `status`) con `ON CONFLICT (id) DO NOTHING`. Si ya existía → `DUPLICATE`.
2. Pasar el registro al módulo dueño del tipo, que escribe sus tablas.
3. Confirmar. Si el módulo falla, se revierte todo y en otra transacción se guarda el registro con estado `REJECTED`.

Que el inbox y las tablas del dominio se escriban en la misma transacción es lo que garantiza "exactamente una vez" aunque la tablet reintente. Además, el inbox guarda el registro original tal como llegó: sirve para auditar y para reprocesar si un rechazo se debió a un error del servidor.

## 4. La tablet: outbox local

- Al registrar cualquier cosa, la tablet escribe en sus tablas de Room **y** en la tabla `outbox` en la misma transacción. O quedan las dos cosas o ninguna.
- Un proceso en segundo plano (WorkManager) envía la cola:
  - inmediatamente después de cada registro nuevo;
  - cada minuto mientras haya pendientes;
  - al recuperar la red.
- Envía en orden de creación y reintenta con espera creciente (1 s, 2 s, 4 s… hasta 1 min).
- Si `serverTime` difiere del reloj de la tablet en más de 2 minutos, la tablet muestra una advertencia: la hora de cada hecho viene de su reloj.

En condiciones normales, una venta llega al servidor en menos de un segundo. Sin internet se acumula y sale sola cuando vuelve.

## 5. Bajada: `GET /api/v1/sync/changes?since={seq}`

La tablet pide lo que cambió desde la última vez.

```json
{
  "changes": [
    { "seq": 1041, "entity": "PRODUCT", "id": "…", "data": { "…": "…" } },
    { "seq": 1042, "entity": "USER", "id": "…", "data": { "name": "…", "role": "CASHIER", "pinHash": "…", "active": true } }
  ],
  "nextSince": 1042,
  "hasMore": false
}
```

Entidades: `PRODUCT`, `BUTCHERY_TEMPLATE`, `USER` (sin hash de contraseña), `DEVICE` (nombre y letra, para mostrar en reportes) y `CASH_SHIFT` (para que las dos tablets sepan si hay turno abierto).

**Por qué una secuencia y no la hora:** los relojes de las tablets pueden estar mal y dos cambios pueden tener la misma hora. Cada cambio a estas entidades toma el siguiente número de una secuencia de PostgreSQL (`change_seq`).

**Una trampa de las secuencias:** si dos transacciones toman los números 10 y 11 y la 11 confirma primero, un cliente que lee en ese instante ve 11, avanza su cursor y nunca ve el 10. Como estas entidades cambian muy poco (las edita el dueño de vez en cuando), la solución simple es suficiente: las escrituras que generan cambios toman un candado de transacción (`pg_advisory_xact_lock`), así que se confirman en el mismo orden en que toman número.

### Stock: `GET /api/v1/stock`

El stock cambia con cada venta, así que no va en el flujo de cambios. Con unos 100 productos, la tablet pide la foto completa (unos cuantos KB) después de cada envío exitoso.

Lo que se muestra en la tablet:

```
stock mostrado = stock del servidor − movimientos locales aún no confirmados
```

Así la tablet ve sus propias ventas al instante y las de la otra tablet en cuanto sincroniza.

### Ciclo de sincronización
1. `push` de lo pendiente.
2. `GET /sync/changes` hasta que `hasMore` sea `false`.
3. `GET /stock`.

## 6. Lectura y reportes (REST, con token de dispositivo)

| Endpoint | Para qué | Req. |
| --- | --- | --- |
| `GET /api/v1/reports/daily?date=2026-12-19` | Ventas del día por método de pago y por usuario | RF-40 |
| `GET /api/v1/butcheries?from=&to=` | Lista de despieces | RF-09 |
| `GET /api/v1/butcheries/{id}` | Entradas, salidas, merma, rendimiento por corte, costo por kg vendible | RF-09 |
| `GET /api/v1/cash-shifts/current` | Turno abierto y efectivo esperado hasta ahora | RF-16 |
| `GET /api/v1/cash-shifts/{id}` | Corte de un turno: esperado vs contado | RF-16 |
| `GET /api/v1/stock/flags` | Productos con stock negativo o ventas marcadas para revisión | RNF-01 |

**Corte de caja sin internet:** la tablet calcula un esperado provisional con lo que tiene (sus ventas y las que ya bajó de la otra tablet) y lo muestra como provisional. El corte definitivo es el del servidor cuando ambas tablets sincronizan.

## 7. Administración (con internet, sesión de dueño)

| Endpoint | Para qué |
| --- | --- |
| `POST /api/v1/auth/login` | Usuario y contraseña → JWT de 15 min |
| `POST /api/v1/devices`, `DELETE /api/v1/devices/{id}` | Registrar y revocar tablets |
| `POST /api/v1/users`, `PUT /api/v1/users/{id}` | Alta, edición, PIN, baja (RF-43) |
| `PUT /api/v1/products/{id}/photo` | Subir la foto de un producto |

Estas acciones son raras y no tiene sentido hacerlas sin internet. Las fotos tampoco: pesan demasiado para la cola de sincronización. El producto se crea sin foto desde la tablet y la foto se sube cuando hay conexión.

## 8. Registros que llegan tarde (D-21, ya aplicado en `07-diseno-etapa1.md`)

Al diseñar la sincronización aparece un caso que `07-diseno-etapa1.md` no resuelve: **los registros pueden llegar tarde y fuera de orden**.

Ejemplo: la tablet B pierde internet a las 18:00 y vende 2 kg de bola a las 18:30. A las 19:00, desde la tablet A, se hace el conteo semanal: hay 5 kg de bola. A las 19:30 vuelve el internet y llega la venta de B.

- **Con el diseño actual**, el conteo guardó "esperado 7 kg, contado 5, diferencia −2" como movimiento `COUNT`. Al llegar la venta de las 18:30 se descuentan 2 kg más: el sistema dice 3 kg, pero hay 5. Y reporta 2 kg de merma que no existieron.
- Con el costo promedio pasa lo mismo: si la venta se valúa con el costo que había cuando *llegó*, una compra registrada tarde lo deja mal.

**Solución adoptada:**

1. **El conteo es un punto de control, no un ajuste.** `stock_count_lines` guarda solo `counted_quantity`, y el movimiento `COUNT` desaparece. El stock de un producto es: *último conteo + movimientos con `occurred_at` posterior al conteo*. La diferencia del conteo (lo que antes era el `COUNT`) se calcula al consultar: *conteo − (conteo anterior + movimientos entre los dos)*. Si llega tarde una venta de las 18:30, cae antes del conteo de las 19:00 y el stock sigue diciendo 5 kg, que es la verdad.
2. **Los costos se calculan al consultar, no al recibir.** `value_cents` solo se guarda donde el costo es un dato de entrada (las compras). El costo de ventas, despieces y mermas lo calcula una función que recorre los movimientos en orden de `occurred_at`. Con el volumen de la carnicería (unos miles de movimientos al mes) esto es instantáneo, y si un día no lo fuera se guarda en caché y se invalida cuando llega un registro con fecha anterior.

La idea de fondo de las dos: **se guardan los hechos y todo lo demás se deriva de ellos**, de modo que el orden de llegada no importa.
