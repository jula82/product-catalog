package pl.jula.productcatalog.attribute.api.dto;

import pl.jula.productcatalog.attribute.domain.AttributeType;

import java.util.UUID;

public record AttributeResponse(
        UUID id,
        String code,
        String name,
        AttributeType type,
        boolean required,
        boolean multiValue,
        UUID dictionaryId
) {
}