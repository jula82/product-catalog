
package pl.jula.productcatalog.attribute.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.port.out.DictionaryStore;
import pl.jula.productcatalog.attribute.domain.Dictionary;
import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.DictionaryEntity;
import pl.jula.productcatalog.attribute.infrastructure.persistence.mapper.DictionaryMapper;
import pl.jula.productcatalog.attribute.infrastructure.persistence.repository.DictionaryRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class DictionaryPersistenceAdapter implements DictionaryStore {

    private final DictionaryRepository repository;
    private final DictionaryMapper mapper;
    private final EntityManager entityManager;

    public DictionaryPersistenceAdapter(
            DictionaryRepository repository,
            DictionaryMapper mapper,
            EntityManager entityManager
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Dictionary> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Dictionary> findByCode(String code) {
        return repository.findByCode(code)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Dictionary> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Dictionary save(Dictionary dictionary) {
        Optional<DictionaryEntity> existing =
                repository.findById(dictionary.id());

        DictionaryEntity entity;

        if (existing.isPresent()) {
            entity = existing.get();
            entity.setCode(dictionary.code());
            entity.setName(dictionary.name());
        } else {
            entity = mapper.toEntity(dictionary);
            entityManager.persist(entity);
        }

        return mapper.toDomain(entity);
    }
}
