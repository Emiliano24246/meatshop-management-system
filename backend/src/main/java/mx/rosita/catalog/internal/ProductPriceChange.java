package mx.rosita.catalog.internal;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import mx.rosita.catalog.PriceChange;

/** Fila del historial de precios. Solo se crea; nunca se edita. */
@Entity
@Table(name = "product_price_changes")
public class ProductPriceChange {

    @Id
    private UUID id;

    private UUID productId;
    private long priceCents;
    private Instant changedAt;
    private UUID changedBy;

    protected ProductPriceChange() {
        // Para JPA
    }

    public ProductPriceChange(UUID productId, long priceCents, Instant changedAt, UUID changedBy) {
        this.id = UUID.randomUUID();
        this.productId = productId;
        this.priceCents = priceCents;
        this.changedAt = changedAt;
        this.changedBy = changedBy;
    }

    public PriceChange toPriceChange() {
        return new PriceChange(priceCents, changedAt, changedBy);
    }
}
