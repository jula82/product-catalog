package pl.jula.productcatalog.attribute.infrastructure.persistence.repository;

import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.DictionaryValueEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DictionaryValueRepository
        extends JpaRepository<DictionaryValueEntity, UUID> {

    List<DictionaryValueEntity> findAllByDictionaryId(UUID dictionaryId);

    Optional<DictionaryValueEntity> findByDictionaryIdAndNormalizedValue(
            UUID dictionaryId,
            String normalizedValue
    );

    boolean existsByDictionaryIdAndNormalizedValue(
            UUID dictionaryId,
            String normalizedValue
    );
}