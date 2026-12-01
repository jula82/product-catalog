
package pl.jula.productcatalog.product.application;

import pl.jula.productcatalog.product.domain.Product;

public record ProductListItem(
        Product product,
        String categoryPath,
        int completedRequiredAttributes,
        int totalRequiredAttributes
) {
}
