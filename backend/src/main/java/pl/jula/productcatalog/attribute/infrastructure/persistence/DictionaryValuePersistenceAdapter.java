
package pl.jula.productcatalog.attribute.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.port.out.DictionaryValueStore;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;
import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.DictionaryValueEntity;
import pl.jula.productcatalog.attribute.infrastructure.persistence.mapper.DictionaryValueMapper;
import pl.jula.productcatalog.attribute.infrastructure.persistence.repository.DictionaryValueRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class DictionaryValuePersistenceAdapter implements DictionaryValueStore {

    private final DictionaryValueRepository repository;
    private final DictionaryValueMapper mapper;

    public DictionaryValuePersistenceAdapter(
            DictionaryValueRepository repository,
            DictionaryValueMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DictionaryValue> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DictionaryValue> findAllByDictionaryId(UUID dictionaryId) {
        return repository.findAllByDictionaryId(dictionaryId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DictionaryValue> findByDictionaryIdAndNormalizedValue(
            UUID dictionaryId,
            String normalizedValue
    ) {
        return repository.findByDictionaryIdAndNormalizedValue(
                        dictionaryId,
                        normalizedValue
                )
                .map(mapper::toDomain);
    }

    @Override
    public DictionaryValue save(DictionaryValue dictionaryValue) {
        Optional<DictionaryValueEntity> existing =
                repository.findById(dictionaryValue.id());

        DictionaryValueEntity entity;

        if (existing.isPresent()) {
            entity = existing.get();
            entity.setDictionaryId(dictionaryValue.dictionaryId());
            entity.setValue(dictionaryValue.value());
            entity.setNormalizedValue(dictionaryValue.normalizedValue());
        } else {
            entity = mapper.toEntity(dictionaryValue);
            entity = repository.save(entity);
        }

        return mapper.toDomain(entity);
    }
}
