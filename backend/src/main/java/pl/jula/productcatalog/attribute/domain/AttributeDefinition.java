
package pl.jula.productcatalog.attribute.domain;

import java.util.UUID;

public record AttributeDefinition(
        UUID id,
        String code,
        String name,
        AttributeType type,
        boolean required,
        boolean multiValue,
        UUID dictionaryId
) {

    public AttributeDefinition {
        if (id == null) {
            throw new IllegalArgumentException("Attribute ID cannot be null");
        }

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Attribute code cannot be empty");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attribute name cannot be empty");
        }

        if (type == null) {
            throw new IllegalArgumentException("Attribute type cannot be null");
        }

        if (type == AttributeType.DICTIONARY && dictionaryId == null) {
            throw new IllegalArgumentException(
                    "Dictionary ID is required for dictionary attributes"
            );
        }

        if (type != AttributeType.DICTIONARY && dictionaryId != null) {
            throw new IllegalArgumentException(
                    "Dictionary ID is only allowed for dictionary attributes"
            );
        }
    }
}
