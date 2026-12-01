
package pl.jula.productcatalog.product.application.port;

import pl.jula.productcatalog.product.application.ProductPage;
import pl.jula.productcatalog.product.application.ProductSearchCriteria;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductStore {

    Optional<Product> findById(UUID id);

    Optional<Product> findByEan(String ean);

    List<Product> findAll();

    List<Product> findAllByIds(List<UUID> ids);

    ProductPage<Product> search(ProductSearchCriteria criteria);

    List<Product> findNextBulkBatch(
            ProductSearchCriteria criteria,
            UUID lastId,
            int batchSize
    );

    Product save(Product product);

    void deleteById(UUID id);

    void replaceAttributeValues(
            List<UUID> productIds,
            UUID attributeId,
            List<ProductAttributeValue> values
    );
}
