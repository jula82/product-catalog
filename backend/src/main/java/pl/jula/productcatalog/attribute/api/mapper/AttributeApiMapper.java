package pl.jula.productcatalog.attribute.api.mapper;

import org.springframework.stereotype.Component;
import pl.jula.productcatalog.attribute.api.dto.AttributeResponse;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;

@Component
public class AttributeApiMapper {

    public AttributeResponse toResponse(AttributeDefinition attribute) {
        return new AttributeResponse(
                attribute.id(),
                attribute.code(),
                attribute.name(),
                attribute.type(),
                attribute.required(),
                attribute.multiValue(),
                attribute.dictionaryId()
        );
    }
}