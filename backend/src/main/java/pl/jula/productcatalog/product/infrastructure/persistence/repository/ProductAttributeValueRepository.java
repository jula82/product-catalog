
package pl.jula.productcatalog.product.infrastructure.persistence.repository;

import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductAttributeValueEntity;

import org.springframework.data.jpa.repository.JpaRepository;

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
}
