
package pl.jula.productcatalog.product.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateProductAttributeValuesRequest(

        @NotNull
        List<@Valid ProductAttributeValueRequest> attributeValues

) {
}
