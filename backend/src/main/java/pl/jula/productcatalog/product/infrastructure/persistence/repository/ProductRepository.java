
package pl.jula.productcatalog.product.infrastructure.persistence.repository;

import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {

    Optional<ProductEntity> findByEan(String ean);
}
