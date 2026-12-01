
package pl.jula.productcatalog.product.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record BulkUpdateProductsRequest(

        @NotNull
        SelectionMode selectionMode,

        List<UUID> productIds,

        @Valid
        ProductBulkFilterRequest filters,

        @NotNull
        UUID attributeId,

        @NotEmpty
        List<@NotNull @Valid ProductAttributeValueRequest> values

) {

    public enum SelectionMode {
        SELECTED,
        FILTERED
    }

    public BulkUpdateProductsRequest {
        if (selectionMode == SelectionMode.SELECTED) {
            if (productIds == null || productIds.isEmpty()) {
                throw new IllegalArgumentException(
                        "Product IDs are required for SELECTED mode"
                );
            }

            if (filters != null) {
                throw new IllegalArgumentException(
                        "Filters cannot be provided in SELECTED mode"
                );
            }
        }

        if (selectionMode == SelectionMode.FILTERED) {
            if (filters == null) {
                throw new IllegalArgumentException(
                        "Filters are required for FILTERED mode"
                );
            }

            if (productIds != null && !productIds.isEmpty()) {
                throw new IllegalArgumentException(
                        "Product IDs cannot be provided in FILTERED mode"
                );
            }
        }

        if (values != null) {
            for (ProductAttributeValueRequest value : values) {
                if (value != null && attributeId != null
                        && !attributeId.equals(value.attributeId())) {
                    throw new IllegalArgumentException(
                            "All values must belong to the selected attribute"
                    );
                }
            }
        }
    }
}
