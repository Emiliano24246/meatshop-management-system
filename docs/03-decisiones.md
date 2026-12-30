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
| Compras | Se surte con proveedores de la zona. No siempre compra media res: también piezas sueltas (costilla, faldas, joroba, pierna de puerco, manitas, costillar, lomo, cabeza de lomo, espinazo) y las despieza |
| Despiece | Gradual y en varios niveles: puede haber una pierna entera sin despiezar junto a piezas sacadas de otra. Varias piezas pueden terminar en el mismo producto (joroba y falda → molida) |
| Corte al momento | Los bisteces se cortan de la pieza al venderlos y cuestan lo mismo por kg que la pieza. Piezas distintas pueden tener precio distinto (cabeza de lomo vs pierna) |
| Merma | Hueso, grasa, sebo y piel se desechan. El hueso de puerco a veces se vende |
| Productos | Solo carne. Chicharrón y manteca se compran hechos, no se elaboran |
| Caja | Un solo cajón de efectivo para las dos tablets |
| Terminales | Dos Mercado Pago Point Smart. Una a veces sale con el repartidor para cobrar pedidos |
| Mostrador | Dos básculas, una en cada extremo del mostrador, cada una con su tablet fija enfrente. Se despieza en bancos de carnicería y lo despiezado se pesa en esas básculas |
| Redondeo | Se redondea el total de lo que pidió el cliente al peso más cercano, no cada corte |
| Efectivo del cajón | Parte del efectivo se usa para pagar compras y gastos. Durante el día a veces se paga desde la caja una entrega (chicharrón) o un gasto (comida de los empleados) |
| Pedidos (etapa 2) | Además de carne, los pedidos pueden incluir productos de otros puestos del mercado: cremería, recaudería, verdura |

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

### D-08. Monolito modular
**Contexto:** D-05 dejó pendiente monolito vs microservicios. Es un negocio con dos usuarios, dos tablets y un desarrollador con 10 h por semana.
**Decisión:** un solo backend Spring Boot dividido en módulos con límites claros (catálogo, inventario, ventas, caja, usuarios, sincronización). Los módulos no leen las tablas de otros; se comunican por servicios públicos o eventos internos.
**Alternativa descartada:** microservicios. Agregan red, despliegues y consistencia distribuida sin un problema real que lo justifique, y cuestan más de operar (RNF-10).
**Consecuencia:** separar un módulo más adelante es posible si un día hace falta (por ejemplo, la tienda en línea).

### D-09. Un producto es a la vez lo que se guarda y lo que se vende
**Contexto:** el bistec se corta de la pieza al momento y cuesta lo mismo por kg que la pieza.
**Decisión:** no hay "producto de venta" separado de "pieza en stock". "Bistec de costilla" es el producto costilla; la forma de corte (bistec, delgado, molido) es una nota en la línea de venta. Las piezas que salen de un despiece (codillo, bola, pulpa…) son productos distintos aunque tengan el mismo precio, para conocer su rendimiento y su stock.

### D-10. El despiece es una transformación general
**Contexto:** se despieza en varios niveles (pierna → bola) y varias piezas pueden dar el mismo producto (joroba + falda → molida).
**Decisión:** un despiece tiene una o más entradas (producto + peso) y una o más salidas (producto + peso). Merma = entradas − salidas. Plantillas opcionales sugieren qué sale de cada pieza para capturar rápido. Cada salida se pesa en la báscula conectada antes de guardarla.
**Alternativa descartada:** un árbol fijo de la res, y estimar las salidas con porcentajes sin pesarlas.

### D-11. Costo promedio ponderado por producto
**Contexto:** RF-09 pide costo real por kg vendible de cada despiece.
**Decisión:** cada producto lleva su costo promedio ponderado. En un despiece, el costo de las entradas se reparte entre los kg de salida por igual; eso da el costo por kg vendible de RF-09.
**Pendiente (etapa 2):** repartir el costo según el valor de cada corte para calcular márgenes (RF-08). Se guarda el historial de precios para poder hacerlo.

### D-12. Merma y conteo físico
**Decisión:** hueso, grasa, sebo y piel son merma (no son productos). El hueso de puerco sí es producto. Se agrega un conteo físico periódico (pesar lo que hay) que registra la diferencia contra el sistema como ajuste.

### D-13. Local-first y folio por tablet
**Contexto:** hay internet estable, pero la caja no puede detenerse si se cae (RNF-01).
**Decisión:** la tablet siempre guarda primero en su base local y sincroniza enseguida; no hay un modo distinto con y sin internet. El folio es una serie por tablet (`A-000123`, `B-000045`).
**Alternativa descartada:** folio consecutivo global asignado por el servidor (no se puede imprimir el ticket sin conexión).

### D-14. El turno es del cajón
**Decisión:** el turno de caja pertenece al único cajón, no a una tablet ni a un usuario. El corte suma el efectivo de las ventas de ambas tablets entre la apertura y el cierre.

### D-15. PIN del dueño para autorizar
**Decisión:** cancelaciones y devoluciones se autorizan con un PIN del dueño validado en la tablet (se sincroniza solo su hash), para que funcione sin internet.

### D-16. Pago con tarjeta registrado a mano
**Contexto:** se evaluó integrar las Point Smart por API, pero una terminal a veces sale con el repartidor y la integración depende de internet.
**Decisión:** en la etapa 1 se registra el método (efectivo, tarjeta, transferencia) y una referencia opcional. El diseño de pagos deja lugar para integrar la API más adelante.

### D-17. Sin descuentos en la etapa 1
**Contexto:** RF-12 mencionaba descuentos, pero el dueño maneja precios únicos.
**Decisión:** la venta no tiene descuentos. Si se necesitan después, se agregan como requerimiento nuevo.

### D-18. Redondeo del total al peso
**Contexto:** el dueño cobra en pesos enteros y redondea el total del cliente.
**Decisión:** cada línea guarda su importe exacto en centavos; solo el total de la venta se redondea al peso más cercano (50 centavos o más sube). La diferencia se guarda como `rounding_cents` y aparece en el ticket, para que líneas + redondeo = total siempre cuadre.
**Por qué no redondear cada línea:** con varios cortes, los redondeos por línea se acumulan; redondear una vez es más justo y más simple de auditar.

### D-19. Dos básculas conectadas, también para el despiece
**Contexto:** se despieza en los bancos y se pesa en las básculas del mostrador.
**Decisión:** las dos básculas del mostrador leen el peso automáticamente (D-02), cada una con su tablet fija. El despiece usa la misma lectura de báscula que la venta.

### D-20. Salidas de efectivo durante el turno
**Contexto:** a veces se paga desde la caja una entrega (chicharrón) o un gasto (comida de empleados). El efectivo que se retira después del corte queda fuera del turno.
**Decisión:** toda salida de efectivo durante el turno se registra con categoría (`SUPPLIER_PAYMENT`, `EXPENSE`, `OTHER`) y motivo. Al registrar una compra se puede marcar "pagada desde caja" y la salida se crea sola. Lo que se retira después del corte no se registra en la etapa 1.

### D-21. Se guardan los hechos; lo demás se deriva
**Contexto:** los registros de una tablet sin internet llegan tarde y fuera de orden. Lo que se calcula al recibirlos (diferencia de un conteo, costo de una venta) queda mal si después llega algo con fecha anterior.
**Decisión:** el conteo físico es un punto de control (stock = último conteo + movimientos posteriores por `occurred_at`) y no genera movimientos. Los costos se calculan al consultar, recorriendo los movimientos por `occurred_at`; solo las compras guardan valor.
**Consecuencia:** el orden de llegada no importa. Si el cálculo se vuelve lento, se agrega una caché que se invalida al llegar un registro con fecha anterior.

### D-22. Maven con Maven Wrapper
**Decisión:** el backend se construye con Maven, usando Maven Wrapper (`mvnw`) para que cualquiera (y la CI) compile con la misma versión sin instalar Maven.
**Alternativa descartada:** Gradle. Funciona igual de bien, pero Maven es lo más común en proyectos Spring empresariales.

### D-23. Stack del backend
**Decisión:**

| Pieza | Elección | Por qué |
| --- | --- | --- |
| Lenguaje | Java 25 (LTS) | La LTS vigente; reemplaza a Java 21 que decía el README |
| Framework | Spring Boot 4.2 | Versión estable actual |
| Base de datos | PostgreSQL 18 | Madura y soportada por servicios administrados (AWS RDS); la 19 es muy reciente |
| Migraciones | Flyway | El esquema vive en SQL versionado; Hibernate solo valida (`ddl-auto=validate`) |
| Módulos | Spring Modulith | Un test verifica los límites entre módulos (D-08). Más adelante, su registro de eventos sirve como Transactional Outbox entre módulos |
| Documentación de API | springdoc-openapi | Swagger UI generado desde el código |
| Tests | JUnit 5 + Testcontainers | Tests de integración contra PostgreSQL real, no H2 |
| Desarrollo local | Docker Compose | Spring Boot levanta la base sola al arrancar |

**Pendiente:** el registro de eventos de Modulith (y su tabla) se agrega cuando aparezca el primer evento entre módulos (`SaleRecorded`).

### D-24. Reglas del catálogo
**Decisión:**
- **La unidad de venta no cambia** después de crear el producto. Las cantidades de sus movimientos están en gramos o en piezas según esa unidad; cambiarla volvería absurdo el historial. Si se capturó mal, se da de baja y se crea otro producto.
- **El nombre no es único.** Dos tablets sin internet podrían crear el mismo corte; por D-13 eso no se rechaza. Los duplicados se resuelven dando de baja uno.
- **El historial de precios incluye el precio inicial** y solo crece cuando el precio cambia.

### D-25. Credenciales y primer dueño
**Decisión:**
- Todos los usuarios tienen PIN de 4 a 6 dígitos. Solo el dueño tiene usuario y contraseña (mínimo 8 caracteres, máximo 72 bytes porque bcrypt ignora lo demás). La base lo garantiza con un `CHECK`.
- Contraseñas y PIN se guardan solo como hash con bcrypt mediante `DelegatingPasswordEncoder`: el prefijo `{bcrypt}` permite cambiar de algoritmo sin invalidar hashes viejos.
- El usuario se guarda en minúsculas: "Roberto" y "roberto" son el mismo.
- El primer dueño se crea al arrancar si no hay usuarios, con las variables `ROSITA_BOOTSTRAP_OWNER_NAME`, `_USERNAME`, `_PASSWORD` y `_PIN`.
**Alternativa descartada:** crear el dueño en una migración de Flyway; su contraseña quedaría en el repositorio, que es público.
