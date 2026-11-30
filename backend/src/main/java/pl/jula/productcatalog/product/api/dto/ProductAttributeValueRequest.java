
package pl.jula.productcatalog.product.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductAttributeValueRequest(

        @NotNull
        UUID attributeId,

        @NotNull
        @PositiveOrZero
        Integer position,

        String textValue,

        BigDecimal numberValue,

        Boolean booleanValue,

        UUID dictionaryValueId

) {
}
