package mx.rosita.catalog;

import java.util.UUID;

/** Un producto tal como lo ven los demás módulos. */
public record ProductDetails(
        UUID id,
        String name,
        Animal animal,
        SaleUnit saleUnit,
        long priceCents,
        boolean sellable,
        boolean active,
        String description,
        String photoUrl) {
}
