
package pl.jula.productcatalog.product.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductAttributeValueResponse(
        UUID attributeId,
        int position,
        String textValue,
        BigDecimal numberValue,
        Boolean booleanValue,
        UUID dictionaryValueId
) {
}
