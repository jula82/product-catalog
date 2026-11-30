package pl.jula.productcatalog.attribute.infrastructure.persistence.repository;

import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.DictionaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DictionaryRepository extends JpaRepository<DictionaryEntity, UUID> {

    Optional<DictionaryEntity> findByCode(String code);

    boolean existsByCode(String code);
}