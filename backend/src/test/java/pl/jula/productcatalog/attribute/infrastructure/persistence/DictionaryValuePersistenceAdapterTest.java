
package pl.jula.productcatalog.attribute.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.domain.Dictionary;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;
import pl.jula.productcatalog.attribute.infrastructure.persistence.repository.DictionaryRepository;
import pl.jula.productcatalog.attribute.infrastructure.persistence.repository.DictionaryValueRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class DictionaryValuePersistenceAdapterTest {

    @Autowired
    private DictionaryValuePersistenceAdapter adapter;

    @Autowired
    private DictionaryRepository dictionaryRepository;

    @Autowired
    private DictionaryValueRepository valueRepository;

    @Autowired
    private DictionaryPersistenceAdapter dictionaryAdapter;

    @Test
    void shouldSaveAndFindDictionaryValueById() {
        // given
        Dictionary dictionary = createDictionary();

        UUID valueId = UUID.randomUUID();

        DictionaryValue value = new DictionaryValue(
                valueId,
                dictionary.id(),
                "Red"
        );

        // when
        DictionaryValue saved = adapter.save(value);

        // then
        assertThat(saved.id()).isEqualTo(valueId);
        assertThat(saved.dictionaryId()).isEqualTo(dictionary.id());
        assertThat(saved.value()).isEqualTo("Red");
        assertThat(saved.normalizedValue()).isEqualTo("red");

        assertThat(adapter.findById(valueId))
                .isPresent()
                .get()
                .extracting(DictionaryValue::value)
                .isEqualTo("Red");
    }

    @Test
    void shouldUpdateExistingDictionaryValue() {
        // given
        Dictionary dictionary = createDictionary();

        UUID valueId = UUID.randomUUID();

        DictionaryValue original = new DictionaryValue(
                valueId,
                dictionary.id(),
                "Red"
        );

        adapter.save(original);

        DictionaryValue updated = new DictionaryValue(
                valueId,
                dictionary.id(),
                "Dark Red"
        );

        // when
        DictionaryValue result = adapter.save(updated);

        // then
        assertThat(result.id()).isEqualTo(valueId);
        assertThat(result.value()).isEqualTo("Dark Red");
        assertThat(result.normalizedValue()).isEqualTo("dark red");

        assertThat(adapter.findById(valueId))
                .isPresent()
                .get()
                .extracting(DictionaryValue::value)
                .isEqualTo("Dark Red");
    }

    @Test
    void shouldFindDictionaryValueByNormalizedValue() {
        // given
        Dictionary dictionary = createDictionary();

        DictionaryValue value = new DictionaryValue(
                UUID.randomUUID(),
                dictionary.id(),
                "  RED  "
        );

        adapter.save(value);

        // when
        var result = adapter.findByDictionaryIdAndNormalizedValue(
                dictionary.id(),
                "red"
        );

        // then
        assertThat(result).isPresent();
        assertThat(result.get().value()).isEqualTo("  RED  ");
        assertThat(result.get().normalizedValue()).isEqualTo("red");
    }

    private Dictionary createDictionary() {
        UUID id = UUID.randomUUID();

        Dictionary dictionary = new Dictionary(
                id,
                "TEST_" + id,
                "Test dictionary"
        );

        dictionaryAdapter.save(dictionary);

        return dictionary;
    }
}
