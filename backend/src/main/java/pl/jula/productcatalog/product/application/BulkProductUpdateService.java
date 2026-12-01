
package pl.jula.productcatalog.product.application;

import org.springframework.stereotype.Service;

import pl.jula.productcatalog.product.domain.ProductAttributeValue;

import java.util.List;
import java.util.UUID;

@Service
public class BulkProductUpdateService {

    private static final int BATCH_SIZE = 500;

    private final ProductService productService;

    public BulkProductUpdateService(ProductService productService) {
        this.productService = productService;
    }

    public int updateSelected(
            List<UUID> productIds,
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        if (productIds == null || productIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one product must be selected"
            );
        }

        List<UUID> distinctIds = productIds.stream()
                .distinct()
                .toList();

        int updatedCount = 0;

        for (int start = 0; start < distinctIds.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, distinctIds.size());
            List<UUID> batch = distinctIds.subList(start, end);

            try {
                updatedCount += productService.bulkUpdateSelectedBatch(
                        batch,
                        attributeId,
                        values
                );
            } catch (RuntimeException exception) {
                if (updatedCount > 0) {
                    throw new PartialBulkUpdateException(
                            updatedCount,
                            exception
                    );
                }

                throw exception;
            }
        }

        return updatedCount;
    }

    public int updateFiltered(
            ProductSearchCriteria criteria,
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        int updatedCount = 0;
        UUID lastId = null;

        while (true) {
            ProductService.BulkBatchResult result;

            try {
                result = productService.bulkUpdateFilteredBatch(
                        criteria,
                        lastId,
                        attributeId,
                        values
                );
            } catch (RuntimeException exception) {
                if (updatedCount > 0) {
                    throw new PartialBulkUpdateException(
                            updatedCount,
                            exception
                    );
                }

                throw exception;
            }

            updatedCount += result.updatedCount();

            if (result.updatedCount() == 0) {
                break;
            }

            if (result.lastId() == null
                    || result.lastId().equals(lastId)) {
                if (updatedCount > 0) {
                    throw new PartialBulkUpdateException(
                            updatedCount,
                            new IllegalStateException(
                                    "Bulk update batch did not advance the pagination cursor"
                            )
                    );
                }

                throw new IllegalStateException(
                        "Bulk update batch did not advance the pagination cursor"
                );
            }

            lastId = result.lastId();
        }

        return updatedCount;
    }
}
