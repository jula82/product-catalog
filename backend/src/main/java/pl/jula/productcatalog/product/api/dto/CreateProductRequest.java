
package pl.jula.productcatalog.product.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateProductRequest(

        @NotBlank
        @Size(min = 8, max = 13)
        String ean,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotNull
        UUID categoryId,

        @NotNull
        List<@Valid ProductAttributeValueRequest> attributeValues

) {
}
