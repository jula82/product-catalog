
package pl.jula.productcatalog.attribute.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.port.out.AttributeStore;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.AttributeEntity;
import pl.jula.productcatalog.attribute.infrastructure.persistence.mapper.AttributeMapper;
import pl.jula.productcatalog.attribute.infrastructure.persistence.repository.AttributeRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class AttributePersistenceAdapter implements AttributeStore {

    private final AttributeRepository repository;
    private final AttributeMapper mapper;
    private final EntityManager entityManager;

    public AttributePersistenceAdapter(
            AttributeRepository repository,
            AttributeMapper mapper,
            EntityManager entityManager
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<AttributeDefinition> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<AttributeDefinition> findByCode(String code) {
        return repository.findByCode(code)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttributeDefinition> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public AttributeDefinition save(AttributeDefinition attribute) {
        Optional<AttributeEntity> existingEntity =
                repository.findById(attribute.id());

        if (existingEntity.isPresent()) {
            AttributeEntity entity = existingEntity.get();

            entity.setCode(attribute.code());
            entity.setName(attribute.name());
            entity.setType(attribute.type());
            entity.setRequired(attribute.required());
            entity.setMultiValue(attribute.multiValue());
            entity.setDictionaryId(attribute.dictionaryId());

            return mapper.toDomain(entity);
        }

        AttributeEntity entity = mapper.toEntity(attribute);
        entityManager.persist(entity);

        return mapper.toDomain(entity);
    }
}
