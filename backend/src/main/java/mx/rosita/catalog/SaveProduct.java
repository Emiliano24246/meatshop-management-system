package mx.rosita.catalog;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Alta o edición de un producto: el contenido de un registro {@code PRODUCT_SAVED}
 * (docs/08-api-sincronizacion.md). Trae el producto completo, no solo lo que cambió.
 *
 * @param id         generado por la tablet que creó el producto
 * @param priceCents por kg o por pieza, según {@code saleUnit}
 * @param occurredAt cuándo hizo el cambio el dueño (reloj de la tablet)
 * @param userId     quién hizo el cambio
 */
public record SaveProduct(
        UUID id,
        String name,
        Animal animal,
        SaleUnit saleUnit,
        long priceCents,
        boolean sellable,
        boolean active,
        String description,
        String photoUrl,
        Instant occurredAt,
        UUID userId) {

    public SaveProduct {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(animal, "animal is required");
        Objects.requireNonNull(saleUnit, "saleUnit is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        Objects.requireNonNull(userId, "userId is required");
    }
}
