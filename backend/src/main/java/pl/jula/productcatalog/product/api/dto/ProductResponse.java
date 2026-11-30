
package pl.jula.productcatalog.product.api.dto;

import pl.jula.productcatalog.product.domain.ProductStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String ean,
        String name,
        UUID categoryId,
        ProductStatus status,
        List<ProductAttributeValueResponse> attributeValues,
        Instant modifiedAt
) {
}
