
package pl.jula.productcatalog.product.application.port;

import pl.jula.productcatalog.product.application.ProductPage;
import pl.jula.productcatalog.product.application.ProductSearchCriteria;
import pl.jula.productcatalog.product.domain.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductStore {

    Optional<Product> findById(UUID id);

    Optional<Product> findByEan(String ean);

    List<Product> findAll();

    ProductPage<Product> search(ProductSearchCriteria criteria);

    Product save(Product product);

    void deleteById(UUID id);
}
