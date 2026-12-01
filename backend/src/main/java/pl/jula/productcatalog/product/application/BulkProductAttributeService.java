package pl.jula.productcatalog.product.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.category.application.CategoryService;
import pl.jula.productcatalog.product.application.port.ProductStore;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BulkProductAttributeService {

    private final ProductStore productStore;
    private final CategoryService categoryService;

    public BulkProductAttributeService(
            ProductStore productStore,
            CategoryService categoryService
    ) {
        this.productStore = productStore;
        this.categoryService = categoryService;
    }

    public List<UUID> getCommonAttributeIds(List<UUID> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one product must be selected"
            );
        }

        List<UUID> distinctIds = productIds.stream()
                .distinct()
                .toList();

        List<Product> products = productStore.findAllByIds(distinctIds);

        if (products.size() != distinctIds.size()) {
            throw new ResourceNotFoundException(
                    "One or more selected products were not found"
            );
        }

        Map<UUID, Set<UUID>> attributesByCategory = new HashMap<>();
        Set<UUID> commonAttributeIds = null;

        for (Product product : products) {
            UUID categoryId = product.getCategoryId();

            Set<UUID> effectiveAttributeIds =
                    attributesByCategory.computeIfAbsent(
                            categoryId,
                            categoryService::getEffectiveAttributeIds
                    );

            if (commonAttributeIds == null) {
                commonAttributeIds = new HashSet<>(effectiveAttributeIds);
            } else {
                commonAttributeIds.retainAll(effectiveAttributeIds);
            }

            if (commonAttributeIds.isEmpty()) {
                break;
            }
        }

        if (commonAttributeIds == null) {
            return List.of();
        }

        return commonAttributeIds.stream()
                .sorted()
                .toList();
    }
}
