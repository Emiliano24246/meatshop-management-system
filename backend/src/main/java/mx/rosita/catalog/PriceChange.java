package mx.rosita.catalog;

import java.time.Instant;
import java.util.UUID;

/** Un precio vigente a partir de {@code changedAt}. El primero es el precio con el que se creó el producto. */
public record PriceChange(long priceCents, Instant changedAt, UUID changedBy) {
}
