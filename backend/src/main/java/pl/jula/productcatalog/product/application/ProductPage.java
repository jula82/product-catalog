
package pl.jula.productcatalog.product.application;

import java.util.List;

public record ProductPage<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public ProductPage {
        content = List.copyOf(content);
    }
}
