
package pl.jula.productcatalog.product.infrastructure.persistence.repository;

import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {

    Optional<ProductEntity> findByEan(String ean);

    @Query("""
            SELECT p
            FROM ProductEntity p
            WHERE
                :query IS NULL
                OR :query = ''
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
                OR p.ean LIKE CONCAT('%', :query, '%')
            """)
    Page<ProductEntity> search(
            @Param("query") String query,
            Pageable pageable
    );
}
