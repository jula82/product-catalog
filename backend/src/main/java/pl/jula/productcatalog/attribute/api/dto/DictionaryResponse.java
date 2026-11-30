package pl.jula.productcatalog.attribute.api.dto;

import java.util.UUID;

public record DictionaryResponse(
        UUID id,
        String code,
        String name
) {
}