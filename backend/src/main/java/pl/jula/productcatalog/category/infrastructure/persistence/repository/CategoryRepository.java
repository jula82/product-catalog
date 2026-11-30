
package pl.jula.productcatalog.category.infrastructure.persistence.repository;

import pl.jula.productcatalog.category.infrastructure.persistence.entity.CategoryEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoryRepository
        extends JpaRepository<CategoryEntity, UUID> {
}
