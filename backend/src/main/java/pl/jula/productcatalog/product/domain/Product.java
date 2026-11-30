
package pl.jula.productcatalog.product.domain;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Product {

    private final UUID id;
    private final Ean ean;
    private String name;
    private UUID categoryId;
    private ProductStatus status;
    private List<ProductAttributeValue> attributeValues;
    private Instant modifiedAt;

    public Product(
            UUID id,
            Ean ean,
            String name,
            UUID categoryId,
            ProductStatus status,
            List<ProductAttributeValue> attributeValues
    ) {
        this(
                id,
                ean,
                name,
                categoryId,
                status,
                attributeValues,
                Instant.now()
        );
    }

    public Product(
            UUID id,
            Ean ean,
            String name,
            UUID categoryId,
            ProductStatus status,
            List<ProductAttributeValue> attributeValues,
            Instant modifiedAt
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (ean == null) {
            throw new IllegalArgumentException("EAN cannot be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        if (status == null) {
            throw new IllegalArgumentException("Product status cannot be null");
        }
        if (modifiedAt == null) {
            throw new IllegalArgumentException("Modified date cannot be null");
        }

        this.id = id;
        this.ean = ean;
        this.name = name;
        this.categoryId = categoryId;
        this.status = status;
        this.attributeValues = copyAttributeValues(attributeValues);
        this.modifiedAt = modifiedAt;
    }

    public void activate(Set<UUID> requiredAttributeIds) {
        if (status == ProductStatus.ACTIVE) {
            throw new IllegalStateException("Product is already active");
        }

        validateCompleteness(requiredAttributeIds, attributeValues);
        this.status = ProductStatus.ACTIVE;
        this.modifiedAt = Instant.now();
    }

    public void updateAttributeValues(
            List<ProductAttributeValue> newValues,
            Set<UUID> requiredAttributeIds
    ) {
        List<ProductAttributeValue> copiedValues =
                copyAttributeValues(newValues);

        if (status == ProductStatus.ACTIVE) {
            validateCompleteness(requiredAttributeIds, copiedValues);
        }

        this.attributeValues = copiedValues;
        this.modifiedAt = Instant.now();
    }

    public void changeCategory(
            UUID newCategoryId,
            List<ProductAttributeValue> newValues,
            Set<UUID> requiredAttributeIds
    ) {
        if (newCategoryId == null) {
            throw new IllegalArgumentException(
                    "Category ID cannot be null"
            );
        }

        List<ProductAttributeValue> copiedValues =
                copyAttributeValues(newValues);

        if (status == ProductStatus.ACTIVE) {
            validateCompleteness(requiredAttributeIds, copiedValues);
        }

        this.categoryId = newCategoryId;
        this.attributeValues = copiedValues;
        this.modifiedAt = Instant.now();
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name cannot be empty"
            );
        }

        this.name = newName;
        this.modifiedAt = Instant.now();
    }

    private void validateCompleteness(
            Set<UUID> requiredAttributeIds,
            List<ProductAttributeValue> values
    ) {
        if (requiredAttributeIds == null) {
            throw new IllegalArgumentException(
                    "Required attribute IDs cannot be null"
            );
        }

        for (UUID requiredId : requiredAttributeIds) {
            boolean hasValue = values.stream()
                    .anyMatch(value ->
                            value.attributeId().equals(requiredId)
                    );

            if (!hasValue) {
                throw new IllegalStateException(
                        "Required attribute is missing: " + requiredId
                );
            }
        }
    }

    private List<ProductAttributeValue> copyAttributeValues(
            List<ProductAttributeValue> values
    ) {
        if (values == null) {
            throw new IllegalArgumentException(
                    "Attribute values cannot be null"
            );
        }

        return List.copyOf(values);
    }

    public UUID getId() {
        return id;
    }

    public Ean getEan() {
        return ean;
    }

    public String getName() {
        return name;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public List<ProductAttributeValue> getAttributeValues() {
        return attributeValues;
    }

    public Instant getModifiedAt() {
        return modifiedAt;
    }
}
