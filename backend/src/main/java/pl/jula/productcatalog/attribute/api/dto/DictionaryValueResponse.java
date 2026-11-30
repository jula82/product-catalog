package pl.jula.productcatalog.attribute.api.dto;

import java.util.UUID;

public record DictionaryValueResponse(
        UUID id,
        UUID dictionaryId,
        String value
) {
}