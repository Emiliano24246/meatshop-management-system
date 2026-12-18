# Hardware

## Equipo de la etapa 1

| Equipo | Para qué | Estado |
| --- | --- | --- |
| 2 tablets Android | App del mostrador: cobro, inventario, despiece | Por conseguir |
| 2 básculas con salida de datos (USB/serial o Bluetooth), una en cada extremo del mostrador | Leer el peso automáticamente en ventas y despiece | Por elegir y comprar |
| Impresora térmica de tickets de 80 mm (Bluetooth, ESC/POS) | Ticket con logo | Por comprar |
| Báscula actual | Respaldo; solo muestra el peso | Ya se tiene |
| Internet | Sincronizar con el backend | Ya se tiene |

Alternativa a considerar: una terminal punto de venta con Android e impresora integrada en lugar de una de las tablets.

## Báscula: cómo conectarla

**Opción elegida a probar:** báscula peso-precio con puerto USB o serial, conectada a la tablet con cable USB OTG (y adaptador USB-serial si hace falta). La app Android lee el puerto con una librería de USB serial.

Ejemplos en el mercado mexicano a evaluar: Rhino BAR-8RS (anunciada con conexión a PC por USB), Torrey MFQ (ficha con puerto USB).

**Antes de comprar, conseguir el manual de comunicación** y confirmar:

- Tipo de puerto y chip (USB CDC, FTDI, CH340, PL2303) o Bluetooth SPP.
- Velocidad (baud rate), bits de datos, paridad.
- Formato del mensaje de peso (por ejemplo `ST,GS,+001.234kg`).
- Si envía el peso continuo o solo cuando se le pide con un comando.
- Si indica peso estable vs inestable.

Comprar **una** báscula, probarla con la tablet y solo después comprar las demás.

## Diseño del software para el hardware

La lectura del peso va detrás de una interfaz, para cambiar de báscula sin tocar el resto:

```kotlin
interface ScaleReader {
    fun weights(): Flow<WeightReading>   // gramos + estable/inestable
}
// Implementaciones: UsbSerialScaleReader, BluetoothScaleReader, ManualScaleReader
```

Igual para la impresora: `TicketPrinter` con una implementación ESC/POS por Bluetooth.

## Opción descartada por ahora

Báscula etiquetadora con código de barras EAN-13 con precio embebido + lector en la caja. Es la más robusta (así trabajan los supermercados) pero cuesta $20,000+ MXN y sobra para dos personas.
