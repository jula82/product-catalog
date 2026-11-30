CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ean VARCHAR(13) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    category_id UUID NOT NULL
        REFERENCES categories(id) ON DELETE RESTRICT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_product_status
        CHECK (status IN ('DRAFT', 'ACTIVE'))
);

CREATE INDEX idx_products_category_id
    ON products(category_id);

CREATE INDEX idx_products_status
    ON products(status);


CREATE TABLE product_attribute_values (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL
        REFERENCES products(id) ON DELETE CASCADE,
    attribute_id UUID NOT NULL
        REFERENCES attributes(id) ON DELETE RESTRICT,

    text_value TEXT,
    number_value NUMERIC(19, 4),
    boolean_value BOOLEAN,
    dictionary_value_id UUID
        REFERENCES dictionary_values(id) ON DELETE RESTRICT,

    position INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT chk_product_attribute_single_value
        CHECK (
            num_nonnulls(
                text_value,
                number_value,
                boolean_value,
                dictionary_value_id
            ) = 1
        ),

    CONSTRAINT chk_product_attribute_position
        CHECK (position >= 0),

    CONSTRAINT uq_product_attribute_position
        UNIQUE (product_id, attribute_id, position)
);

CREATE INDEX idx_product_attribute_values_product
    ON product_attribute_values(product_id);

CREATE INDEX idx_product_attribute_values_attribute
    ON product_attribute_values(attribute_id);

CREATE INDEX idx_product_attribute_values_dictionary
    ON product_attribute_values(dictionary_value_id);