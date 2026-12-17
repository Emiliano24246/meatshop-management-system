# Decisiones tomadas

Cada decisión con su contexto. Si una cambia, se marca como reemplazada y se agrega la nueva.

## Negocio (respuestas del dueño, diciembre 2026)

| Tema | Decisión |
| --- | --- |
| Sucursales | Se instala solo en la que opera al 100%. La otra es almacén en el mismo mercado; sin traspasos |
| Usuarios | El dueño y su trabajador hacen todo: cobran, toman y preparan pedidos |
| Internet | Estable, contratado |
| Cobro | Efectivo, 2 terminales Mercado Pago y transferencia |
| Precios | Únicos, sin mayoreo ni descuentos por ahora |
| Inventario | Compra media res cada semana y piezas según necesidad, y despieza. Hoy registra en notas. Quiere conocer rendimiento y merma |
| Pedidos | Llegan por teléfono y WhatsApp; difíciles de atender en hora pico. Un repartidor en bicicleta, unos 20 min máximo |
| Pago en línea | Contra entrega al inicio; en línea (Mercado Pago) en la etapa 3 |
| Costos mensuales | Hosting y comisiones: por acordar con el dueño cuando el MVP funcione |
| Marca | "Carnicería y Tocinería Rosita". No tiene logo ni fotos: hay que crearlos |
| Factura | Los clientes no la piden |
| Tiempo de desarrollo | Unas 10 h por semana. Este proyecto va antes que el de microservicios bancarios |

## Técnicas

### D-01. El despiece entra en la etapa 1
**Contexto:** el dueño compra media res y despieza; quiere datos de rendimiento y merma.
**Decisión:** RF-07 y RF-09 son parte del MVP.
**Consecuencia:** el inventario no puede ser solo "kg por corte"; necesita registrar compras, despieces y movimientos.

### D-02. Lectura automática de la báscula
**Contexto:** el dueño quiere comprar básculas que registren y exporten el peso automáticamente.
**Decisión:** la app lee el peso de la báscula; la captura manual queda como respaldo.
**Consecuencia:** hay que elegir una báscula con salida de datos documentada (ver `04-hardware.md`).

### D-03. Básculas "todo en uno" descartadas como sistema
**Contexto:** existen básculas etiquetadoras con su propio software de venta (Torrey W-Label, Rhino BAETS), de unos $20,000–$28,000 MXN.
**Decisión:** no reemplazan al sistema: no hacen despiece, rendimiento, inventario real, pedidos ni tienda en línea. Pueden servir como hardware si se integran por código de barras EAN-13, pero no es la opción inicial.

### D-04. App nativa Android para el mostrador
**Contexto:** la caja debe leer la báscula (USB o Bluetooth), imprimir tickets térmicos y funcionar sin internet. En Android, el acceso web a puertos seriales por USB apenas está llegando.
**Decisión:** la app del mostrador y las tablets es nativa en **Kotlin**. Una sola app con roles (cajero, dueño y, en la etapa 2, repartidor).
**Alternativa descartada:** app web en una computadora de mostrador (funciona, pero agrega un equipo y deja las tablets con otra interfaz).
**Consecuencia:** base de datos local en la tablet (Room/SQLite) y sincronización con el backend.

### D-05. Backend en Java / Spring Boot con PostgreSQL
**Contexto:** es el stack fuerte del desarrollador y el que quiere mostrar en su CV.
**Decisión:** API REST en Spring Boot, PostgreSQL como base de datos.
**Pendiente:** decidir monolito modular vs microservicios (ver `05-arquitectura-preliminar.md`).

### D-06. La tienda en línea es web
**Contexto:** los clientes no van a instalar una app para pedir carne, y la página debe aparecer en Google.
**Decisión:** la tienda pública (etapa 2) es web. Framework por definir.

### D-07. Unidades
**Decisión:** dinero en centavos (`long`), peso en gramos. Nunca `double` para dinero.
