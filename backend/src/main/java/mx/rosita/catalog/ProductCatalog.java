package mx.rosita.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import mx.rosita.catalog.internal.Product;
import mx.rosita.catalog.internal.ProductPriceChange;
import mx.rosita.catalog.internal.ProductPriceChangeRepository;
import mx.rosita.catalog.internal.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Puerta de entrada al módulo de catálogo. Los demás módulos usan esta clase,
 * nunca las entidades ni los repositorios de {@code catalog.internal}.
 */
@Service
public class ProductCatalog {

    private final ProductRepository products;
    private final ProductPriceChangeRepository priceChanges;

    ProductCatalog(ProductRepository products, ProductPriceChangeRepository priceChanges) {
        this.products = products;
        this.priceChanges = priceChanges;
    }

    /**
     * Crea el producto si no existe o lo reemplaza con los datos recibidos
     * (gana la última escritura recibida, docs/07-diseno-etapa1.md sección 9).
     * Si el precio es nuevo o cambió, lo agrega al historial.
     *
     * @throws IllegalArgumentException si los datos no son válidos
     */
    @Transactional
    public ProductDetails save(SaveProduct command) {
        Optional<Product> existing = products.findById(command.id());

        Product product;
        boolean priceChanged;
        if (existing.isPresent()) {
            product = existing.get();
            priceChanged = product.update(command);
        } else {
            product = products.save(Product.create(command));
            priceChanged = true;
        }

        if (priceChanged) {
            priceChanges.save(new ProductPriceChange(
                    product.getId(), product.getPriceCents(), command.occurredAt(), command.userId()));
        }
        return product.toDetails();
    }

    @Transactional(readOnly = true)
    public Optional<ProductDetails> findById(UUID id) {
        return products.findById(id).map(Product::toDetails);
    }

    /** Precios del producto, del más antiguo al más reciente. */
    @Transactional(readOnly = true)
    public List<PriceChange> priceHistory(UUID productId) {
        return priceChanges.findByProductIdOrderByChangedAtAsc(productId).stream()
                .map(ProductPriceChange::toPriceChange)
                .toList();
    }
}
