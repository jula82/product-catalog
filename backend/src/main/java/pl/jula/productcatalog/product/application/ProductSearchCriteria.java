package pl.jula.productcatalog.product.application;

import pl.jula.productcatalog.product.domain.ProductStatus;

import java.util.UUID;

public record ProductSearchCriteria(
        String query,
        UUID categoryId,
        ProductStatus status,
        UUID attributeId,
        UUID dictionaryValueId,
        int page,
        int size,
        String sortBy,
        String direction
) {
    public ProductSearchCriteria {
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "updatedAt";
        }

        if (!sortBy.equals("name") && !sortBy.equals("updatedAt")) {
            throw new IllegalArgumentException(
                    "Unsupported sort field: " + sortBy
            );
        }

        if (direction == null || direction.isBlank()) {
            direction = "DESC";
        }

        direction = direction.toUpperCase();

        if (!direction.equals("ASC") && !direction.equals("DESC")) {
            throw new IllegalArgumentException(
                    "Sort direction must be ASC or DESC"
            );
        }

        if ((attributeId == null) != (dictionaryValueId == null)) {
            throw new IllegalArgumentException(
                    "Attribute ID and dictionary value ID must be provided together"
            );
        }
    }
}