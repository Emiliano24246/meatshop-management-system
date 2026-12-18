# Requerimientos

Prioridad: **E1** = etapa 1 (MVP), **E2** = etapa 2, **E3** = etapa 3.

## Funcionales

### 1. Catálogo e inventario

| ID | Requerimiento | Etapa |
| --- | --- | --- |
| RF-01 | Alta, edición y baja de productos: nombre del corte, tipo de carne (res, cerdo), foto, descripción | E1 |
| RF-02 | Unidad de venta por producto: por kilo o por pieza, con precio por kg o por pieza | E1 |
| RF-03 | Stock en kg (o piezas), descontado automáticamente con cada venta | E1 |
| RF-04 | Entradas de mercancía: media res, piezas completas o cortes, con peso y costo | E1 |
| RF-05 | Ajustes de inventario con motivo: merma, recorte, producto dañado | E1 |
| RF-06 | Alerta de stock bajo por corte | E2 |
| RF-07 | Despiece: una media res o pieza entra con su peso y costo; al despiezar se registra cuántos kg sale de cada corte y cuánta merma | E1 |
| RF-08 | Margen por corte: precio de venta contra costo real por kg después de merma | E2 |
| RF-09 | Reporte de rendimiento de cada despiece: % de cada corte, % de merma y costo real por kg vendible | E1 |

### 2. Punto de venta

| ID | Requerimiento | Etapa |
| --- | --- | --- |
| RF-10 | Pantalla de venta en la app Android, con cortes en tarjetas con foto y búsqueda rápida | E1 |
| RF-11 | Peso leído automáticamente de la báscula; captura manual como respaldo. Total = kg × precio por kg | E1 |
| RF-12 | Varias líneas por venta y total (sin descuentos en la etapa 1, ver D-17) | E1 |
| RF-13 | Cobro en efectivo (con cambio), terminal Mercado Pago o transferencia | E1 |
| RF-14 | Ticket con diseño propio en impresora térmica de 80 mm: logo, fecha, quién cobró, líneas con peso y precio, total, folio | E1 |
| RF-15 | Cancelación o devolución con autorización del dueño | E1 |
| RF-16 | Apertura y corte de caja por turno: efectivo esperado vs contado | E1 |
| RF-18 | Seguir vendiendo sin internet y sincronizar al volver | E1 |

### 3. Pedidos a domicilio

| ID | Requerimiento | Etapa |
| --- | --- | --- |
| RF-20 | Captura de pedidos por teléfono o WhatsApp desde la app del mostrador | E2 |
| RF-21 | Tablero de pedidos por estado: recibido, preparando, listo, en camino, entregado, cancelado | E2 |
| RF-22 | Ajuste de peso real al preparar: se pide "1 kg", se sirven 1.08 kg y el total se recalcula (los clientes ya aceptan esta variación) | E2 |
| RF-23 | Asignación al repartidor y vista del repartidor en celular | E2 |
| RF-24 | Zona de cobertura: radio inicial de 4–5 km (unos 20 min en bicicleta) y costo de envío | E2 |
| RF-26 | Seguimiento del repartidor en mapa | E3 |
| RF-27 | Pedidos con productos de otros puestos del mercado (cremería, recaudería, verdura), sin inventario propio | E2 |

### 4. Tienda en línea y página web

| ID | Requerimiento | Etapa |
| --- | --- | --- |
| RF-30 | Página pública: quiénes somos, ubicación en el mercado, horarios, contacto | E2 |
| RF-31 | Catálogo público con fotos, precios y disponibilidad en tiempo real | E2 |
| RF-32 | Registro e inicio de sesión de clientes; direcciones guardadas | E2 |
| RF-33 | Carrito por kg o pieza, con nota ("corte delgado", "sin grasa") y aviso de peso aproximado | E2 |
| RF-34 | Validar que la dirección esté dentro de la zona de entrega | E2 |
| RF-35 | Pago contra entrega: efectivo, terminal Mercado Pago o transferencia | E2 |
| RF-36 | Seguimiento del estado del pedido y notificaciones | E2 |
| RF-37 | Historial de pedidos y "volver a pedir" | E3 |
| RF-39 | Pago en línea con Mercado Pago | E3 |

### 5. Panel del dueño y reportes

| ID | Requerimiento | Etapa |
| --- | --- | --- |
| RF-40 | Ventas del día por método de pago y por usuario | E1 |
| RF-41 | Cortes más vendidos y kg vendidos por periodo | E2 |
| RF-42 | Comparativo por semana o mes | E2 |
| RF-43 | Gestión de usuarios y permisos por rol | E1 |
| RF-44 | Bitácora de acciones sensibles: cancelaciones, ajustes de stock, cambios de precio | E2 |
| RF-45 | Exportar reportes a Excel o PDF | E3 |
| RF-46 | Rendimiento y merma a lo largo del tiempo: por proveedor, semana y tipo de pieza | E2 |

## No funcionales

| ID | Requerimiento | Por qué |
| --- | --- | --- |
| RNF-01 | La caja cobra sin internet y sincroniza después sin duplicar ventas | Una caja caída es dinero perdido |
| RNF-02 | Registrar una venta de 3 cortes en menos de 30 segundos | En hora pico hay fila |
| RNF-03 | Mostrador y tienda en línea no pueden vender dos veces el último kilo | Evitar vender lo que no hay |
| RNF-04 | Contraseñas cifradas, permisos por rol, HTTPS | Hay dinero y datos de clientes |
| RNF-05 | Nunca guardar datos de tarjeta | Evita cargar con PCI |
| RNF-06 | Aviso de privacidad para clientes registrados | Ley mexicana de protección de datos |
| RNF-07 | Pantallas grandes, pocos pasos, uso táctil con manos ocupadas | Usuarios no técnicos |
| RNF-08 | Respaldos diarios automáticos de la base de datos | Perder ventas no es opción |
| RNF-09 | Logs, métricas y alertas | Saber qué falló antes de que llamen |
| RNF-10 | Costo mensual de operación bajo | Es un negocio pequeño |

## Fuera de alcance por ahora

Segunda sucursal y traspasos (hoy es almacén en el mismo mercado), facturación electrónica (los clientes no la piden), precios de mayoreo, programa de lealtad, nómina y contabilidad.
