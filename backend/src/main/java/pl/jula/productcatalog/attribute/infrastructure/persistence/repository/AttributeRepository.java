
package pl.jula.productcatalog.attribute.infrastructure.persistence.repository;

import pl.jula.productcatalog.attribute.infrastructure.persistence.entity.AttributeEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AttributeRepository
        extends JpaRepository<AttributeEntity, UUID> {

    Optional<AttributeEntity> findByCode(String code);

    boolean existsByCode(String code);
}
