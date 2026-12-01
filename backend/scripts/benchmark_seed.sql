
BEGIN;

SET LOCAL synchronous_commit = OFF;

-- This generator must only run against an empty demo database.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM products)
       OR EXISTS (SELECT 1 FROM categories)
       OR EXISTS (SELECT 1 FROM attributes)
       OR EXISTS (SELECT 1 FROM dictionaries)
       OR EXISTS (SELECT 1 FROM dictionary_values)
       OR EXISTS (SELECT 1 FROM category_attributes)
       OR EXISTS (SELECT 1 FROM product_attribute_values)
    THEN
        RAISE EXCEPTION
            'Database is not empty. Refusing to seed demo data.';
    END IF;
END $$;

-- 1. Generate 500 categories in 15 independent binary trees.
-- Each tree has up to 6 levels (depth 0..5).

CREATE TEMP TABLE seed_categories ON COMMIT DROP AS
WITH category_numbers AS (
    SELECT
        n AS category_no,
        ((n - 1) % 15) + 1 AS group_no,
        ((n - 1) / 15) + 1 AS local_no
    FROM generate_series(1, 500) AS numbers(n)
)
SELECT
    category_no,
    md5('demo-category-' || category_no)::uuid AS id,
    group_no,
    local_no,
    CASE
        WHEN local_no = 1 THEN NULL::uuid
        ELSE md5(
            'demo-category-' ||
            (floor((local_no - 2)::numeric / 2)::integer * 15 + group_no)
        )::uuid
    END AS parent_id,
    floor(log(2, local_no::numeric))::integer AS depth
FROM category_numbers;

INSERT INTO categories (id, name, parent_id)
SELECT id, 'Category ' || lpad(category_no::text, 3, '0'), parent_id
FROM seed_categories
WHERE depth = 0;

DO $$
DECLARE
    current_depth integer;
BEGIN
    FOR current_depth IN 1..5 LOOP
        INSERT INTO categories (id, name, parent_id)
        SELECT
            id,
            'Category ' || lpad(category_no::text, 3, '0'),
            parent_id
        FROM seed_categories
        WHERE depth = current_depth;
    END LOOP;
END $$;

-- 2. Generate 10 dictionaries.

CREATE TEMP TABLE seed_dictionaries ON COMMIT DROP AS
SELECT
    n AS dictionary_no,
    md5('demo-dictionary-' || n)::uuid AS id
FROM generate_series(1, 10) AS numbers(n);

INSERT INTO dictionaries (id, code, name)
SELECT
    id,
    'demo_dictionary_' || dictionary_no,
    'Demo Dictionary ' || dictionary_no
FROM seed_dictionaries;

-- 3. Generate 50,000 dictionary values.
-- 10 dictionaries x 5,000 values.

CREATE TEMP TABLE seed_dictionary_values ON COMMIT DROP AS
SELECT
    d.dictionary_no,
    v.value_no,
    md5(
        'demo-dictionary-value-' ||
        d.dictionary_no || '-' || v.value_no
    )::uuid AS id
FROM seed_dictionaries d
CROSS JOIN generate_series(1, 5000) AS v(value_no);

INSERT INTO dictionary_values (
    id,
    dictionary_id,
    value,
    normalized_value
)
SELECT
    dv.id,
    d.id,
    'Value ' || lpad(dv.value_no::text, 4, '0'),
    lower('Value ' || lpad(dv.value_no::text, 4, '0'))
FROM seed_dictionary_values dv
JOIN seed_dictionaries d
    ON d.dictionary_no = dv.dictionary_no;

-- 4. Generate 300 attributes:
-- 75 TEXT, 75 NUMBER, 75 BOOLEAN, 75 DICTIONARY.

CREATE TEMP TABLE seed_attributes ON COMMIT DROP AS
SELECT
    n AS attribute_no,
    md5('demo-attribute-' || n)::uuid AS id,
    CASE (n - 1) % 4
        WHEN 0 THEN 'TEXT'
        WHEN 1 THEN 'NUMBER'
        WHEN 2 THEN 'BOOLEAN'
        ELSE 'DICTIONARY'
    END AS type,
    ((n - 1) % 5 = 0) AS required,
    (n % 17 = 0) AS multi_valued,
    CASE
        WHEN (n - 1) % 4 = 3
        THEN (((n - 1) / 4) % 10) + 1
        ELSE NULL
    END AS dictionary_no
FROM generate_series(1, 300) AS numbers(n);

INSERT INTO attributes (
    id,
    code,
    name,
    type,
    required,
    multi_valued,
    dictionary_id
)
SELECT
    a.id,
    'demo_attribute_' || a.attribute_no,
    'Attribute ' || a.attribute_no,
    a.type,
    a.required,
    a.multi_valued,
    d.id
FROM seed_attributes a
LEFT JOIN seed_dictionaries d
    ON d.dictionary_no = a.dictionary_no;

-- 5. Assign 20 attributes to each of 15 root categories.
-- Descendants inherit the same 20 attributes from their root.

CREATE TEMP TABLE seed_category_attributes ON COMMIT DROP AS
SELECT
    g.group_no,
    a.attribute_no,
    md5('demo-category-' || g.group_no)::uuid AS root_category_id,
    a.id AS attribute_id
FROM generate_series(1, 15) AS g(group_no)
CROSS JOIN generate_series(1, 20) AS offsets(attribute_offset)
JOIN seed_attributes a
    ON a.attribute_no = ((g.group_no - 1) * 20) + offsets.attribute_offset;

INSERT INTO category_attributes (category_id, attribute_id)
SELECT root_category_id, attribute_id
FROM seed_category_attributes;

-- 6. Generate 200,000 products with valid EAN-13 checksums.

INSERT INTO products (
    id,
    ean,
    name,
    category_id,
    status,
    version,
    created_at,
    updated_at
)
SELECT
    md5('demo-product-' || p.n)::uuid,
    p.base_ean ||
        ((10 - (checksum.weighted_sum % 10)) % 10)::text,
    'Product ' || lpad(p.n::text, 6, '0'),
    c.id,
    CASE WHEN p.n % 10 = 0 THEN 'DRAFT' ELSE 'ACTIVE' END,
    0,
    p.created_at,
    p.created_at +
        LEAST(p.n % 30, p.n % 730) * INTERVAL '1 day'
FROM (
    SELECT
        n,
        lpad((200000000000::bigint + n)::text, 12, '0') AS base_ean,
        CURRENT_TIMESTAMP - (n % 730) * INTERVAL '1 day' AS created_at,
        ((n - 1) % 500) + 1 AS category_no
    FROM generate_series(1, 200000) AS numbers(n)
) p
JOIN seed_categories c
    ON c.category_no = p.category_no
CROSS JOIN LATERAL (
    SELECT SUM(
        CASE
            WHEN digit.position % 2 = 0
            THEN digit.value * 3
            ELSE digit.value
        END
    ) AS weighted_sum
    FROM generate_series(1, 12) AS positions(position)
    CROSS JOIN LATERAL (
        SELECT substring(p.base_ean FROM positions.position FOR 1)::integer AS value,
               positions.position
    ) digit
) checksum;

-- 7. Generate exactly 20 attribute values per product.
-- These match the attributes inherited from the product category's root.

INSERT INTO product_attribute_values (
    product_id,
    attribute_id,
    text_value,
    number_value,
    boolean_value,
    dictionary_value_id,
    position
)
SELECT
    md5('demo-product-' || p.n)::uuid,
    ca.attribute_id,
    CASE WHEN a.type = 'TEXT'
         THEN 'Text value ' || (p.n % 1000) END,
    CASE WHEN a.type = 'NUMBER'
         THEN ((p.n % 10000) + 1)::numeric END,
    CASE WHEN a.type = 'BOOLEAN'
         THEN (p.n % 2 = 0) END,
    dv.id,
    0
FROM generate_series(1, 200000) AS p(n)
JOIN seed_categories c
    ON c.category_no = ((p.n - 1) % 500) + 1
JOIN seed_category_attributes ca
    ON ca.group_no = c.group_no
JOIN seed_attributes a
    ON a.attribute_no = ca.attribute_no
LEFT JOIN seed_dictionary_values dv
    ON a.type = 'DICTIONARY'
    AND dv.dictionary_no = a.dictionary_no
    AND dv.value_no = (p.n % 5000) + 1;

-- 8. Validate generated data.

DO $$
BEGIN
    IF (SELECT COUNT(*) FROM categories) <> 500 THEN
        RAISE EXCEPTION 'Expected 500 categories';
    END IF;

    IF (SELECT COUNT(*) FROM attributes) <> 300 THEN
        RAISE EXCEPTION 'Expected 300 attributes';
    END IF;

    IF (SELECT COUNT(*) FROM dictionary_values) <> 50000 THEN
        RAISE EXCEPTION 'Expected 50000 dictionary values';
    END IF;

    IF (SELECT COUNT(*) FROM category_attributes) <> 300 THEN
        RAISE EXCEPTION 'Expected 300 root category attribute assignments';
    END IF;

    IF (SELECT COUNT(*) FROM products) <> 200000 THEN
        RAISE EXCEPTION 'Expected 200000 products';
    END IF;

    IF (SELECT COUNT(*) FROM product_attribute_values) <> 4000000 THEN
        RAISE EXCEPTION 'Expected 4000000 product attribute values';
    END IF;

    IF EXISTS (
        WITH RECURSIVE category_ancestors AS (
            SELECT id AS category_id, id AS ancestor_id, parent_id
            FROM categories
            UNION ALL
            SELECT ca.category_id, parent.id, parent.parent_id
            FROM category_ancestors ca
            JOIN categories parent ON parent.id = ca.parent_id
        ),
        effective_required AS (
            SELECT DISTINCT ca.category_id, a.id AS attribute_id
            FROM category_ancestors ca
            JOIN category_attributes cat ON cat.category_id = ca.ancestor_id
            JOIN attributes a ON a.id = cat.attribute_id
            WHERE a.required = true
        )
        SELECT 1
        FROM products p
        JOIN effective_required er ON er.category_id = p.category_id
        LEFT JOIN product_attribute_values pav
            ON pav.product_id = p.id
            AND pav.attribute_id = er.attribute_id
        WHERE p.status = 'ACTIVE'
          AND pav.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Some ACTIVE products are missing inherited required attribute values';
    END IF;

END $$;

COMMIT;
