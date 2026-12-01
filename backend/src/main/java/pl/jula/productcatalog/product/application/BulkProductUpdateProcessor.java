
package pl.jula.productcatalog.product.application;

import org.springframework.stereotype.Service;

import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;

import java.util.List;
import java.util.UUID;

@Service
public class BulkProductUpdateProcessor {

    private final ProductService productService;

    public BulkProductUpdateProcessor(
            ProductService productService
    ) {
        this.productService = productService;
    }

    public int processBatch(
            List<Product> products,
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        if (products == null || products.isEmpty()) {
            return 0;
        }

        List<UUID> productIds = products.stream()
                .map(Product::getId)
                .distinct()
                .toList();

        return productService.bulkUpdateSelectedBatch(
                productIds,
                attributeId,
                values
        );
    }
}
