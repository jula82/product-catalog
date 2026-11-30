
package pl.jula.productcatalog.attribute.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.port.out.AttributeStore;
import pl.jula.productcatalog.attribute.application.port.out.DictionaryStore;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.domain.AttributeType;
import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AttributeService {

    private final AttributeStore attributeStore;
    private final DictionaryStore dictionaryStore;

    public AttributeService(
            AttributeStore attributeStore,
            DictionaryStore dictionaryStore
    ) {
        this.attributeStore = attributeStore;
        this.dictionaryStore = dictionaryStore;
    }

    public AttributeDefinition create(
            String code,
            String name,
            AttributeType type,
            boolean required,
            boolean multiValue,
            UUID dictionaryId
    ) {
        if (attributeStore.findByCode(code).isPresent()) {
            throw new IllegalStateException(
                    "Attribute code already exists: " + code
            );
        }

        validateDictionary(type, dictionaryId);

        AttributeDefinition attribute = new AttributeDefinition(
                UUID.randomUUID(),
                code,
                name,
                type,
                required,
                multiValue,
                dictionaryId
        );

        return attributeStore.save(attribute);
    }

    public AttributeDefinition update(
            UUID id,
            String name,
            AttributeType type,
            boolean required,
            boolean multiValue,
            UUID dictionaryId
    ) {
        AttributeDefinition existing = getById(id);

        validateDictionary(type, dictionaryId);

        AttributeDefinition updated = new AttributeDefinition(
                existing.id(),
                existing.code(),
                name,
                type,
                required,
                multiValue,
                dictionaryId
        );

        return attributeStore.save(updated);
    }

    private void validateDictionary(
            AttributeType type,
            UUID dictionaryId
    ) {
        if (type == AttributeType.DICTIONARY) {
            if (dictionaryId == null) {
                throw new IllegalArgumentException(
                        "Dictionary ID is required for DICTIONARY attributes."
                );
            }

            dictionaryStore.findById(dictionaryId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Dictionary not found: " + dictionaryId
                    ));
        } else if (dictionaryId != null) {
            throw new IllegalArgumentException(
                    "Dictionary ID can only be set for DICTIONARY attributes."
            );
        }
    }

    @Transactional(readOnly = true)
    public AttributeDefinition getById(UUID id) {
        return attributeStore.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attribute not found: " + id
                ));
    }

    @Transactional(readOnly = true)
    public List<AttributeDefinition> getAll() {
        return attributeStore.findAll();
    }
}
