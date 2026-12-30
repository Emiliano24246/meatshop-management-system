package mx.rosita.catalog.internal;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import mx.rosita.catalog.Animal;
import mx.rosita.catalog.ProductDetails;
import mx.rosita.catalog.SaleUnit;
import mx.rosita.catalog.SaveProduct;

/**
 * Producto del catálogo. Es a la vez lo que se guarda en el refrigerador y lo que se vende (D-09).
 *
 * <p>Las reglas viven aquí, no en el servicio, para poder probarlas sin Spring ni base de datos.
 */
@Entity
@Table(name = "products")
public class Product {

    static final int NAME_MAX_LENGTH = 80;
    static final int TEXT_MAX_LENGTH = 500;

    @Id
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Animal animal;

    @Enumerated(EnumType.STRING)
    private SaleUnit saleUnit;

    private long priceCents;
    private boolean sellable;
    private boolean active;
    private String description;
    private String photoUrl;
    private Instant createdAt;
    private Instant updatedAt;

    protected Product() {
        // Para JPA
    }

    public static Product create(SaveProduct command) {
        var product = new Product();
        product.id = command.id();
        product.saleUnit = command.saleUnit();
        product.createdAt = command.occurredAt();
        product.apply(command);
        return product;
    }

    /**
     * Aplica una edición completa del producto.
     *
     * @return {@code true} si cambió el precio, para registrarlo en el historial
     * @throws IllegalArgumentException si los datos no son válidos o si intenta cambiar la unidad de venta
     */
    public boolean update(SaveProduct command) {
        if (command.saleUnit() != saleUnit) {
            throw new IllegalArgumentException(
                    "saleUnit cannot change (product %s is sold by %s)".formatted(id, saleUnit));
        }
        long previousPrice = priceCents;
        apply(command);
        return priceCents != previousPrice;
    }

    private void apply(SaveProduct command) {
        // Se valida todo antes de asignar, para no dejar la entidad a medias
        String validName = requireName(command.name());
        long validPrice = requirePositivePrice(command.priceCents());
        String validDescription = optionalText(command.description(), "description");
        String validPhotoUrl = optionalText(command.photoUrl(), "photoUrl");

        name = validName;
        animal = command.animal();
        priceCents = validPrice;
        sellable = command.sellable();
        active = command.active();
        description = validDescription;
        photoUrl = validPhotoUrl;
        updatedAt = command.occurredAt();
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        String trimmed = name.strip();
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException("name must be at most %d characters".formatted(NAME_MAX_LENGTH));
        }
        return trimmed;
    }

    private static long requirePositivePrice(long priceCents) {
        if (priceCents <= 0) {
            throw new IllegalArgumentException("priceCents must be positive, was " + priceCents);
        }
        return priceCents;
    }

    /** Texto opcional: vacío se guarda como null. */
    private static String optionalText(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.length() > TEXT_MAX_LENGTH) {
            throw new IllegalArgumentException("%s must be at most %d characters".formatted(field, TEXT_MAX_LENGTH));
        }
        return trimmed;
    }

    public ProductDetails toDetails() {
        return new ProductDetails(id, name, animal, saleUnit, priceCents, sellable, active, description, photoUrl);
    }

    public UUID getId() {
        return id;
    }

    public long getPriceCents() {
        return priceCents;
    }
}
