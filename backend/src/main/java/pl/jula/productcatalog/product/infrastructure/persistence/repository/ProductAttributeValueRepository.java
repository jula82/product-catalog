
package pl.jula.productcatalog.product.infrastructure.persistence.repository;

import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductAttributeValueEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ProductAttributeValueRepository
        extends JpaRepository<ProductAttributeValueEntity, UUID> {

    List<ProductAttributeValueEntity> findAllByProductId(UUID productId);

    List<ProductAttributeValueEntity> findAllByProductIdIn(
            Collection<UUID> productIds
    );

    void deleteAllByProductId(UUID productId);

    @Modifying
    @Query("""
            DELETE FROM ProductAttributeValueEntity value
            WHERE value.productId IN :productIds
              AND value.attributeId = :attributeId
            """)
    int deleteAllByProductIdsAndAttributeId(
            @Param("productIds") Collection<UUID> productIds,
            @Param("attributeId") UUID attributeId
    );
}
