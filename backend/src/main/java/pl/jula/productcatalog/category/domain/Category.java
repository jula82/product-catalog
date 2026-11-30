
package pl.jula.productcatalog.category.domain;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Category {

    private final UUID id;
    private String name;
    private UUID parentId;
    private final Set<UUID> attributeIds;

    public Category(
            UUID id,
            String name,
            UUID parentId,
            Set<UUID> attributeIds
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }

        validateName(name);
        validateParent(id, parentId);

        this.id = id;
        this.name = name;
        this.parentId = parentId;
        this.attributeIds = new HashSet<>(
                attributeIds == null ? Set.of() : attributeIds
        );
    }

    public void rename(String newName) {
        validateName(newName);
        this.name = newName;
    }

    public void changeParent(UUID newParentId) {
        validateParent(id, newParentId);
        this.parentId = newParentId;
    }

    public void assignAttribute(UUID attributeId) {
        if (attributeId == null) {
            throw new IllegalArgumentException("Attribute ID cannot be null");
        }

        attributeIds.add(attributeId);
    }

    public void removeAttribute(UUID attributeId) {
        attributeIds.remove(attributeId);
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty"
            );
        }
    }

    private static void validateParent(UUID id, UUID parentId) {
        if (id.equals(parentId)) {
            throw new IllegalArgumentException(
                    "Category cannot be its own parent"
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getParentId() {
        return parentId;
    }

    public Set<UUID> getAttributeIds() {
        return Set.copyOf(attributeIds);
    }
}
