
package pl.jula.productcatalog.attribute.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.port.out.DictionaryStore;
import pl.jula.productcatalog.attribute.application.port.out.DictionaryValueStore;
import pl.jula.productcatalog.attribute.domain.Dictionary;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;
import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DictionaryService {

    private final DictionaryStore dictionaryStore;
    private final DictionaryValueStore dictionaryValueStore;

    public DictionaryService(
            DictionaryStore dictionaryStore,
            DictionaryValueStore dictionaryValueStore
    ) {
        this.dictionaryStore = dictionaryStore;
        this.dictionaryValueStore = dictionaryValueStore;
    }

    public Dictionary createDictionary(String code, String name) {
        if (dictionaryStore.findByCode(code).isPresent()) {
            throw new IllegalStateException(
                    "Dictionary with code '" + code + "' already exists"
            );
        }

        Dictionary dictionary = new Dictionary(
                UUID.randomUUID(),
                code,
                name
        );

        return dictionaryStore.save(dictionary);
    }

    public Dictionary getDictionary(UUID id) {
        return dictionaryStore.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dictionary not found: " + id
                ));
    }

    @Transactional(readOnly = true)
    public List<Dictionary> getAllDictionaries() {
        return dictionaryStore.findAll();
    }

    public DictionaryValue addValue(UUID dictionaryId, String value) {
        Dictionary dictionary = getDictionary(dictionaryId);

        DictionaryValue dictionaryValue = new DictionaryValue(
                UUID.randomUUID(),
                dictionary.id(),
                value
        );

        if (dictionaryValueStore
                .findByDictionaryIdAndNormalizedValue(
                        dictionary.id(),
                        dictionaryValue.normalizedValue()
                ).isPresent()) {
            throw new IllegalStateException(
                    "This value already exists in the dictionary"
            );
        }

        return dictionaryValueStore.save(dictionaryValue);
    }

    @Transactional(readOnly = true)
    public List<DictionaryValue> getValues(UUID dictionaryId) {
        getDictionary(dictionaryId);

        return dictionaryValueStore.findAllByDictionaryId(dictionaryId);
    }
}
