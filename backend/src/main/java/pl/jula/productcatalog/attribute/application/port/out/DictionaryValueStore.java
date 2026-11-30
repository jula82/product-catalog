package pl.jula.productcatalog.attribute.application.port.out;

import pl.jula.productcatalog.attribute.domain.DictionaryValue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DictionaryValueStore {

    Optional<DictionaryValue> findById(UUID id);

    List<DictionaryValue> findAllByDictionaryId(UUID dictionaryId);

    Optional<DictionaryValue> findByDictionaryIdAndNormalizedValue(
            UUID dictionaryId,
            String normalizedValue
    );

    DictionaryValue save(DictionaryValue dictionaryValue);
}