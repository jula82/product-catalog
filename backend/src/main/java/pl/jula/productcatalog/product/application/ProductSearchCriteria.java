
package pl.jula.productcatalog.product.application;

public record ProductSearchCriteria(
        String query,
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

        if (direction == null || direction.isBlank()) {
            direction = "DESC";
        }
    }
}
