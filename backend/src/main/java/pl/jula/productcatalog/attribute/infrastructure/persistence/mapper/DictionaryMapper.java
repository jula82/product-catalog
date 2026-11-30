package pl.jula.productcatalog.attribute.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import pl.jula.productcatalog.attribute.domain.Dictionary;
import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.DictionaryEntity;

@Component
public class DictionaryMapper {

    public Dictionary toDomain(DictionaryEntity entity) {
        return new Dictionary(
                entity.getId(),
                entity.getCode(),
                entity.getName()
        );
    }

    public DictionaryEntity toEntity(Dictionary dictionary) {
        DictionaryEntity entity = new DictionaryEntity();

        entity.setId(dictionary.id());
        entity.setCode(dictionary.code());
        entity.setName(dictionary.name());

        return entity;
    }
}