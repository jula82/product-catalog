package pl.jula.productcatalog.attribute.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;
import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.DictionaryValueEntity;

@Component
public class DictionaryValueMapper {

    public DictionaryValue toDomain(DictionaryValueEntity entity) {
        return new DictionaryValue(
                entity.getId(),
                entity.getDictionaryId(),
                entity.getValue(),
                entity.getNormalizedValue()
        );
    }

    public DictionaryValueEntity toEntity(DictionaryValue dictionaryValue) {
        DictionaryValueEntity entity = new DictionaryValueEntity();

        entity.setId(dictionaryValue.id());
        entity.setDictionaryId(dictionaryValue.dictionaryId());
        entity.setValue(dictionaryValue.value());
        entity.setNormalizedValue(dictionaryValue.normalizedValue());

        return entity;
    }
}