package pl.jula.productcatalog.category.api.mapper;

import org.springframework.stereotype.Component;
import pl.jula.productcatalog.category.api.dto.CategoryResponse;
import pl.jula.productcatalog.category.domain.Category;

@Component
public class CategoryApiMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getParentId(),
                category.getAttributeIds()
        );
    }
}