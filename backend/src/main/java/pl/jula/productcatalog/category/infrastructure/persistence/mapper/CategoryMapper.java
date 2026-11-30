
package pl.jula.productcatalog.category.infrastructure.persistence.mapper;

import pl.jula.productcatalog.category.domain.Category;
import pl.jula.productcatalog.category.infrastructure.persistence.entity.CategoryEntity;

import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toDomain(CategoryEntity entity) {
        return new Category(
                entity.getId(),
                entity.getName(),
                entity.getParentId(),
                entity.getAttributeIds()
        );
    }

    public CategoryEntity toEntity(Category category) {
        CategoryEntity entity = new CategoryEntity();

        entity.setId(category.getId());
        entity.setName(category.getName());
        entity.setParentId(category.getParentId());
        entity.setAttributeIds(category.getAttributeIds());

        return entity;
    }
}
