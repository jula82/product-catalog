
package pl.jula.productcatalog.product.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record ChangeProductCategoryRequest(

        @NotNull
        UUID categoryId,

        @NotNull
        List<@Valid ProductAttributeValueRequest> attributeValues

) {
}
