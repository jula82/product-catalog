CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    parent_id UUID REFERENCES categories(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_category_not_own_parent
        CHECK (parent_id IS NULL OR parent_id <> id)
);

CREATE INDEX idx_categories_parent_id ON categories(parent_id);

CREATE TABLE dictionaries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dictionary_values (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    dictionary_id UUID NOT NULL REFERENCES dictionaries(id) ON DELETE RESTRICT,
    value VARCHAR(255) NOT NULL,
    normalized_value VARCHAR(255) NOT NULL,
    CONSTRAINT uq_dictionary_normalized_value
        UNIQUE (dictionary_id, normalized_value)
);

CREATE INDEX idx_dictionary_values_search
    ON dictionary_values(dictionary_id, normalized_value);

CREATE TABLE attributes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(20) NOT NULL,
    required BOOLEAN NOT NULL DEFAULT FALSE,
    multi_valued BOOLEAN NOT NULL DEFAULT FALSE,
    dictionary_id UUID REFERENCES dictionaries(id) ON DELETE RESTRICT,
    CONSTRAINT chk_attribute_type
        CHECK (type IN ('TEXT', 'NUMBER', 'BOOLEAN', 'DICTIONARY')),
    CONSTRAINT chk_attribute_dictionary
        CHECK (
            (type = 'DICTIONARY' AND dictionary_id IS NOT NULL)
            OR
            (type <> 'DICTIONARY' AND dictionary_id IS NULL)
        )
);

CREATE TABLE category_attributes (
    category_id UUID NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    attribute_id UUID NOT NULL REFERENCES attributes(id) ON DELETE RESTRICT,
    PRIMARY KEY (category_id, attribute_id)
);

CREATE INDEX idx_category_attributes_attribute_id
    ON category_attributes(attribute_id);