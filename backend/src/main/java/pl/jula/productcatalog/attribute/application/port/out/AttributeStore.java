
package pl.jula.productcatalog.attribute.application.port.out;

import pl.jula.productcatalog.attribute.domain.AttributeDefinition;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttributeStore {

    Optional<AttributeDefinition> findById(UUID id);

    Optional<AttributeDefinition> findByCode(String code);

    List<AttributeDefinition> findAll();

    AttributeDefinition save(AttributeDefinition attribute);
}
