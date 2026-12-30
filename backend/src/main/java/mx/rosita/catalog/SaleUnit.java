package mx.rosita.catalog;

/**
 * Cómo se vende y se cuenta un producto (RF-02).
 *
 * <p>Define la unidad de todas sus cantidades: gramos para {@link #KG}, piezas para {@link #PIECE}.
 * Por eso no puede cambiar después de crear el producto.
 */
public enum SaleUnit {
    KG,
    PIECE
}
