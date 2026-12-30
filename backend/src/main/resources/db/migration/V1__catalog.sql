-- Catálogo de productos (docs/07-diseno-etapa1.md, sección 3).
-- Los IDs los genera quien crea el registro (la tablet), por eso no hay DEFAULT.

CREATE TABLE products (
    id          uuid         PRIMARY KEY,
    name        varchar(80)  NOT NULL,
    animal      varchar(10)  NOT NULL CHECK (animal IN ('BEEF', 'PORK')),
    sale_unit   varchar(10)  NOT NULL CHECK (sale_unit IN ('KG', 'PIECE')),
    -- Por kg si sale_unit = KG, por pieza si sale_unit = PIECE (D-07: centavos)
    price_cents bigint       NOT NULL CHECK (price_cents > 0),
    sellable    boolean      NOT NULL,
    active      boolean      NOT NULL,
    description varchar(500),
    photo_url   varchar(500),
    created_at  timestamptz  NOT NULL,
    updated_at  timestamptz  NOT NULL
);

-- Historial de precios: bitácora (RF-44) y reparto de costo por valor (D-11, etapa 2).
-- Solo se agregan filas; nunca se editan.
CREATE TABLE product_price_changes (
    id          uuid         PRIMARY KEY,
    product_id  uuid         NOT NULL REFERENCES products (id),
    price_cents bigint       NOT NULL CHECK (price_cents > 0),
    changed_at  timestamptz  NOT NULL,
    -- Llave foránea a users cuando exista ese módulo
    changed_by  uuid         NOT NULL
);

CREATE INDEX idx_product_price_changes_product ON product_price_changes (product_id, changed_at);
