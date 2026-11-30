
package pl.jula.productcatalog.category.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.port.out.AttributeStore;
import pl.jula.productcatalog.category.application.port.out.CategoryStore;
import pl.jula.productcatalog.category.domain.Category;
import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {

    private final CategoryStore categoryStore;
    private final AttributeStore attributeStore;

    public CategoryService(
            CategoryStore categoryStore,
            AttributeStore attributeStore
    ) {
        this.categoryStore = categoryStore;
        this.attributeStore = attributeStore;
    }

    public Category create(String name, UUID parentId) {
        if (parentId != null && categoryStore.findById(parentId).isEmpty()) {
            throw new ResourceNotFoundException(
                    "Parent category not found: " + parentId
            );
        }

        Category category = new Category(
                UUID.randomUUID(),
                name,
                parentId,
                Set.of()
        );

        return categoryStore.save(category);
    }

    @Transactional(readOnly = true)
    public Category getById(UUID id) {
        return categoryStore.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found: " + id
                ));
    }

    @Transactional(readOnly = true)
    public List<Category> getAll() {
        return categoryStore.findAll();
    }

    @Transactional(readOnly = true)
    public Set<UUID> getEffectiveAttributeIds(UUID categoryId) {
        Set<UUID> effectiveAttributeIds = new HashSet<>();
        Set<UUID> visitedCategoryIds = new HashSet<>();

        Category currentCategory = getById(categoryId);

        while (currentCategory != null) {
            if (!visitedCategoryIds.add(currentCategory.getId())) {
                throw new IllegalStateException(
                        "Cycle detected in category hierarchy: "
                                + currentCategory.getId()
                );
            }

            effectiveAttributeIds.addAll(
                    currentCategory.getAttributeIds()
            );

            UUID parentId = currentCategory.getParentId();

            currentCategory = parentId == null
                    ? null
                    : getById(parentId);
        }

        return Set.copyOf(effectiveAttributeIds);
    }

    public Category rename(UUID id, String newName) {
        Category category = getById(id);
        category.rename(newName);

        return categoryStore.save(category);
    }

    public Category assignAttribute(UUID categoryId, UUID attributeId) {
        Category category = getById(categoryId);

        attributeStore.findById(attributeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attribute not found: " + attributeId
                ));

        category.assignAttribute(attributeId);

        return categoryStore.save(category);
    }
}
