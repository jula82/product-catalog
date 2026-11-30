
package pl.jula.productcatalog.attribute.infrastructure.persistence.mapper;

import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.AttributeEntity;

import org.springframework.stereotype.Component;

@Component
public class AttributeMapper {

    public AttributeDefinition toDomain(AttributeEntity entity) {
        return new AttributeDefinition(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getType(),
                entity.isRequired(),
                entity.isMultiValue(),
                entity.getDictionaryId()
        );
    }

    public AttributeEntity toEntity(AttributeDefinition attribute) {
        AttributeEntity entity = new AttributeEntity();

        entity.setId(attribute.id());
        entity.setCode(attribute.code());
        entity.setName(attribute.name());
        entity.setType(attribute.type());
        entity.setRequired(attribute.required());
        entity.setMultiValue(attribute.multiValue());
        entity.setDictionaryId(attribute.dictionaryId());

        return entity;
    }
}
