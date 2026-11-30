
package pl.jula.productcatalog.category.application.port.out;

import pl.jula.productcatalog.category.domain.Category;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface CategoryStore {

    Optional<Category> findById(UUID id);

    Category save(Category category);
    List<Category> findAll();
}
