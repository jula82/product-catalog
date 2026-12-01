
package pl.jula.productcatalog.category.infrastructure.persistence.repository;

import pl.jula.productcatalog.category.infrastructure.persistence.entity.CategoryEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface CategoryRepository
        extends JpaRepository<CategoryEntity, UUID> {

    @Query("""
            SELECT DISTINCT category
            FROM CategoryEntity category
            LEFT JOIN FETCH category.attributeIds
            """)
    List<CategoryEntity> findAllWithAttributes();
}
