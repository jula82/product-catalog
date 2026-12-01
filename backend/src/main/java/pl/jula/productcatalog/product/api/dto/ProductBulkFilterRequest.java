
package pl.jula.productcatalog.product.api.dto;

import pl.jula.productcatalog.product.domain.ProductStatus;

import java.util.UUID;

public record ProductBulkFilterRequest(
        String query,
        UUID categoryId,
        ProductStatus status,
        UUID attributeId,
        UUID dictionaryValueId
) {
    public ProductBulkFilterRequest {
        if ((attributeId == null) != (dictionaryValueId == null)) {
            throw new IllegalArgumentException(
                    "Attribute ID and dictionary value ID must be provided together"
            );
        }
    }
}
