package mx.rosita.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Instant;
import java.util.UUID;
import mx.rosita.catalog.Animal;
import mx.rosita.catalog.SaleUnit;
import mx.rosita.catalog.SaveProduct;
import org.junit.jupiter.api.Test;

/** Reglas del producto, sin Spring ni base de datos. */
class ProductTests {

    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final UUID OWNER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-29T17:00:00Z");

    private static SaveProduct bola(String name, long priceCents) {
        return new SaveProduct(PRODUCT_ID, name, Animal.PORK, SaleUnit.KG, priceCents,
                true, true, null, null, NOW, OWNER_ID);
    }

    @Test
    void createsProductWithTrimmedName() {
        var product = Product.create(bola("  Bola de puerco  ", 16_000));

        var details = product.toDetails();
        assertThat(details.name()).isEqualTo("Bola de puerco");
        assertThat(details.priceCents()).isEqualTo(16_000);
        assertThat(details.saleUnit()).isEqualTo(SaleUnit.KG);
    }

    @Test
    void rejectsBlankName() {
        assertThatIllegalArgumentException().isThrownBy(() -> Product.create(bola("   ", 16_000)));
        assertThatIllegalArgumentException().isThrownBy(() -> Product.create(bola(null, 16_000)));
    }

    @Test
    void rejectsNameLongerThanLimit() {
        String tooLong = "x".repeat(Product.NAME_MAX_LENGTH + 1);

        assertThatIllegalArgumentException().isThrownBy(() -> Product.create(bola(tooLong, 16_000)));
    }

    @Test
    void rejectsZeroOrNegativePrice() {
        assertThatIllegalArgumentException().isThrownBy(() -> Product.create(bola("Bola", 0)));
        assertThatIllegalArgumentException().isThrownBy(() -> Product.create(bola("Bola", -100)));
    }

    @Test
    void blankOptionalTextIsStoredAsNull() {
        var command = new SaveProduct(PRODUCT_ID, "Bola", Animal.PORK, SaleUnit.KG, 16_000,
                true, true, "   ", "", NOW, OWNER_ID);

        var details = Product.create(command).toDetails();

        assertThat(details.description()).isNull();
        assertThat(details.photoUrl()).isNull();
    }

    @Test
    void updateReportsPriceChangeOnlyWhenPriceDiffers() {
        var product = Product.create(bola("Bola", 16_000));

        assertThat(product.update(bola("Bola de puerco", 16_000))).isFalse();
        assertThat(product.update(bola("Bola de puerco", 17_000))).isTrue();
        assertThat(product.toDetails().priceCents()).isEqualTo(17_000);
    }

    @Test
    void updateCannotChangeSaleUnit() {
        var product = Product.create(bola("Bola", 16_000));
        var byPiece = new SaveProduct(PRODUCT_ID, "Bola", Animal.PORK, SaleUnit.PIECE, 16_000,
                true, true, null, null, NOW, OWNER_ID);

        assertThatIllegalArgumentException().isThrownBy(() -> product.update(byPiece));
    }

    @Test
    void invalidUpdateLeavesProductUnchanged() {
        var product = Product.create(bola("Bola", 16_000));

        assertThatIllegalArgumentException().isThrownBy(() -> product.update(bola("Bola nueva", 0)));

        assertThat(product.toDetails().name()).isEqualTo("Bola");
        assertThat(product.toDetails().priceCents()).isEqualTo(16_000);
    }
}
