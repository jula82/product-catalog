
-- Enables efficient substring searches using trigram indexes.
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Case-insensitive substring search in product names.
CREATE INDEX idx_products_name_trgm
    ON products
    USING GIN (LOWER(name) gin_trgm_ops);

-- Substring search in EAN.
CREATE INDEX idx_products_ean_trgm
    ON products
    USING GIN (ean gin_trgm_ops);

-- Efficient filtering by attribute and dictionary value,
-- while locating matching products.
CREATE INDEX idx_pav_attribute_dictionary_product
    ON product_attribute_values (
        attribute_id,
        dictionary_value_id,
        product_id
    );
