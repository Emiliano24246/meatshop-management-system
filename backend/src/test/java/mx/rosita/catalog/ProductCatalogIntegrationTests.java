package mx.rosita.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Instant;
import java.util.UUID;
import mx.rosita.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

/**
 * Prueba de integración del módulo de catálogo: levanta solo este módulo
 * (Spring Modulith) contra un PostgreSQL real con las migraciones de Flyway.
 */
@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class ProductCatalogIntegrationTests {

    private static final UUID OWNER_ID = UUID.randomUUID();
    private static final Instant MONDAY = Instant.parse("2026-12-28T15:00:00Z");
    private static final Instant TUESDAY = Instant.parse("2026-12-29T15:00:00Z");

    @Autowired
    ProductCatalog catalog;

    private static SaveProduct costilla(UUID id, long priceCents, Instant at) {
        return new SaveProduct(id, "Costilla de res", Animal.BEEF, SaleUnit.KG, priceCents,
                true, true, "Se vende entera o en bistec", null, at, OWNER_ID);
    }

    @Test
    void savingNewProductStoresItAndRecordsInitialPrice() {
        var id = UUID.randomUUID();

        catalog.save(costilla(id, 18_000, MONDAY));

        assertThat(catalog.findById(id)).hasValueSatisfying(product -> {
            assertThat(product.name()).isEqualTo("Costilla de res");
            assertThat(product.priceCents()).isEqualTo(18_000);
        });
        assertThat(catalog.priceHistory(id))
                .containsExactly(new PriceChange(18_000, MONDAY, OWNER_ID));
    }

    @Test
    void changingPriceAppendsToHistory() {
        var id = UUID.randomUUID();
        catalog.save(costilla(id, 18_000, MONDAY));

        catalog.save(costilla(id, 19_500, TUESDAY));

        assertThat(catalog.findById(id)).hasValueSatisfying(
                product -> assertThat(product.priceCents()).isEqualTo(19_500));
        assertThat(catalog.priceHistory(id)).containsExactly(
                new PriceChange(18_000, MONDAY, OWNER_ID),
                new PriceChange(19_500, TUESDAY, OWNER_ID));
    }

    @Test
    void savingSamePriceAgainDoesNotDuplicateHistory() {
        var id = UUID.randomUUID();
        catalog.save(costilla(id, 18_000, MONDAY));

        catalog.save(costilla(id, 18_000, TUESDAY));

        assertThat(catalog.priceHistory(id)).hasSize(1);
    }

    @Test
    void rejectedEditDoesNotChangeStoredProduct() {
        var id = UUID.randomUUID();
        catalog.save(costilla(id, 18_000, MONDAY));
        var byPiece = new SaveProduct(id, "Costilla de res", Animal.BEEF, SaleUnit.PIECE, 18_000,
                true, true, null, null, TUESDAY, OWNER_ID);

        assertThatIllegalArgumentException().isThrownBy(() -> catalog.save(byPiece));

        assertThat(catalog.findById(id)).hasValueSatisfying(
                product -> assertThat(product.saleUnit()).isEqualTo(SaleUnit.KG));
    }

    @Test
    void unknownProductIsEmpty() {
        assertThat(catalog.findById(UUID.randomUUID())).isEmpty();
    }
}
