
package pl.jula.productcatalog.category.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.category.application.port.out.CategoryStore;
import pl.jula.productcatalog.category.domain.Category;
import pl.jula.productcatalog.category.infrastructure.persistence.entity.CategoryEntity;
import pl.jula.productcatalog.category.infrastructure.persistence.mapper.CategoryMapper;
import pl.jula.productcatalog.category.infrastructure.persistence.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class CategoryPersistenceAdapter implements CategoryStore {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;
    private final EntityManager entityManager;

    public CategoryPersistenceAdapter(
            CategoryRepository repository,
            CategoryMapper mapper,
            EntityManager entityManager
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Category save(Category category) {
        Optional<CategoryEntity> existingEntity =
                repository.findById(category.getId());

        if (existingEntity.isPresent()) {
            CategoryEntity entity = existingEntity.get();

            entity.setName(category.getName());
            entity.setParentId(category.getParentId());
            entity.setAttributeIds(category.getAttributeIds());

            return mapper.toDomain(entity);
        }

        CategoryEntity entity = mapper.toEntity(category);

        entityManager.persist(entity);

        return mapper.toDomain(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
