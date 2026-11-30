
package pl.jula.productcatalog.product.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductAttributeValue(
        UUID attributeId,
        int position,
        String textValue,
        BigDecimal numberValue,
        Boolean booleanValue,
        UUID dictionaryValueId
) {

    public ProductAttributeValue {
        if (attributeId == null) {
            throw new IllegalArgumentException(
                    "Attribute ID cannot be null"
            );
        }

        if (position < 0) {
            throw new IllegalArgumentException(
                    "Position cannot be negative"
            );
        }

        int populatedValues = 0;

        if (textValue != null) populatedValues++;
        if (numberValue != null) populatedValues++;
        if (booleanValue != null) populatedValues++;
        if (dictionaryValueId != null) populatedValues++;

        if (populatedValues != 1) {
            throw new IllegalArgumentException(
                    "Exactly one attribute value must be provided"
            );
        }
    }

    public static ProductAttributeValue text(
            UUID attributeId,
            int position,
            String value
    ) {
        return new ProductAttributeValue(
                attributeId, position, value, null, null, null
        );
    }

    public static ProductAttributeValue number(
            UUID attributeId,
            int position,
            BigDecimal value
    ) {
        return new ProductAttributeValue(
                attributeId, position, null, value, null, null
        );
    }

    public static ProductAttributeValue bool(
            UUID attributeId,
            int position,
            boolean value
    ) {
        return new ProductAttributeValue(
                attributeId, position, null, null, value, null
        );
    }

    public static ProductAttributeValue dictionary(
            UUID attributeId,
            int position,
            UUID dictionaryValueId
    ) {
        return new ProductAttributeValue(
                attributeId, position, null, null, null,
                dictionaryValueId
        );
    }
}
