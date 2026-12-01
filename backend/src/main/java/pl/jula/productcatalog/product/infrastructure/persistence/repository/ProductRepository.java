
package pl.jula.productcatalog.product.infrastructure.persistence.repository;

import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {

    Optional<ProductEntity> findByEan(String ean);

    @Query(
            value = """
                    WITH RECURSIVE category_tree(id) AS (
                        SELECT c.id
                        FROM categories c
                        WHERE c.id = :categoryId

                        UNION ALL

                        SELECT child.id
                        FROM categories child
                        JOIN category_tree parent
                            ON child.parent_id = parent.id
                    )
                    SELECT p.*
                    FROM products p
                    WHERE
                        (
                            :query IS NULL
                            OR :query = ''
                            OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
                            OR p.ean LIKE CONCAT('%', :query, '%')
                        )
                        AND (
                            CAST(:status AS varchar) IS NULL
                            OR p.status = CAST(:status AS varchar)
                        )
                        AND (
                            :categoryId IS NULL
                            OR p.category_id IN (
                                SELECT id FROM category_tree
                            )
                        )
                        AND (
                            :attributeId IS NULL
                            OR EXISTS (
                                SELECT 1
                                FROM product_attribute_values pav
                                WHERE pav.product_id = p.id
                                  AND pav.attribute_id = :attributeId
                                  AND pav.dictionary_value_id = :dictionaryValueId
                            )
                        )
                    ORDER BY
                        CASE
                            WHEN CAST(:sortBy AS varchar) = 'name'
                             AND CAST(:direction AS varchar) = 'ASC'
                            THEN p.name
                        END ASC,
                        CASE
                            WHEN CAST(:sortBy AS varchar) = 'name'
                             AND CAST(:direction AS varchar) = 'DESC'
                            THEN p.name
                        END DESC,
                        CASE
                            WHEN CAST(:sortBy AS varchar) = 'updatedAt'
                             AND CAST(:direction AS varchar) = 'ASC'
                            THEN p.updated_at
                        END ASC,
                        CASE
                            WHEN CAST(:sortBy AS varchar) = 'updatedAt'
                             AND CAST(:direction AS varchar) = 'DESC'
                            THEN p.updated_at
                        END DESC,
                        p.id ASC
                    """,
            countQuery = """
                    WITH RECURSIVE category_tree(id) AS (
                        SELECT c.id
                        FROM categories c
                        WHERE c.id = :categoryId

                        UNION ALL

                        SELECT child.id
                        FROM categories child
                        JOIN category_tree parent
                            ON child.parent_id = parent.id
                    )
                    SELECT COUNT(*)
                    FROM products p
                    WHERE
                        (
                            :query IS NULL
                            OR :query = ''
                            OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
                            OR p.ean LIKE CONCAT('%', :query, '%')
                        )
                        AND (
                            CAST(:status AS varchar) IS NULL
                            OR p.status = CAST(:status AS varchar)
                        )
                        AND (
                            :categoryId IS NULL
                            OR p.category_id IN (
                                SELECT id FROM category_tree
                            )
                        )
                        AND (
                            :attributeId IS NULL
                            OR EXISTS (
                                SELECT 1
                                FROM product_attribute_values pav
                                WHERE pav.product_id = p.id
                                  AND pav.attribute_id = :attributeId
                                  AND pav.dictionary_value_id = :dictionaryValueId
                            )
                        )
                    """,
            nativeQuery = true
    )
    Page<ProductEntity> search(
            @Param("query") String query,
            @Param("categoryId") UUID categoryId,
            @Param("status") String status,
            @Param("attributeId") UUID attributeId,
            @Param("dictionaryValueId") UUID dictionaryValueId,
            @Param("sortBy") String sortBy,
            @Param("direction") String direction,
            Pageable pageable
    );

    @Query(
            value = """
                    WITH RECURSIVE category_tree(id) AS (
                        SELECT c.id
                        FROM categories c
                        WHERE c.id = :categoryId

                        UNION ALL

                        SELECT child.id
                        FROM categories child
                        JOIN category_tree parent
                            ON child.parent_id = parent.id
                    )
                    SELECT p.*
                    FROM products p
                    WHERE
                        (
                            :query IS NULL
                            OR :query = ''
                            OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
                            OR p.ean LIKE CONCAT('%', :query, '%')
                        )
                        AND (
                            CAST(:status AS varchar) IS NULL
                            OR p.status = CAST(:status AS varchar)
                        )
                        AND (
                            :categoryId IS NULL
                            OR p.category_id IN (
                                SELECT id FROM category_tree
                            )
                        )
                        AND (
                            :attributeId IS NULL
                            OR EXISTS (
                                SELECT 1
                                FROM product_attribute_values pav
                                WHERE pav.product_id = p.id
                                  AND pav.attribute_id = :attributeId
                                  AND pav.dictionary_value_id = :dictionaryValueId
                            )
                        )
                        AND (
                            CAST(:lastId AS uuid) IS NULL
                            OR p.id > CAST(:lastId AS uuid)
                        )
                    ORDER BY p.id ASC
                    LIMIT :batchSize
                    """,
            nativeQuery = true
    )
    List<ProductEntity> findNextBulkBatch(
            @Param("query") String query,
            @Param("categoryId") UUID categoryId,
            @Param("status") String status,
            @Param("attributeId") UUID attributeId,
            @Param("dictionaryValueId") UUID dictionaryValueId,
            @Param("lastId") UUID lastId,
            @Param("batchSize") int batchSize
    );
}
