
package pl.jula.productcatalog.attribute.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.domain.Dictionary;
import pl.jula.productcatalog.attribute.infrastructure.persistence.repository.DictionaryRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class DictionaryPersistenceAdapterTest {

    @Autowired
    private DictionaryPersistenceAdapter adapter;

    @Autowired
    private DictionaryRepository repository;

    @Test
    void shouldSaveAndFindDictionaryById() {
        // given
        UUID id = UUID.randomUUID();

        Dictionary dictionary = new Dictionary(
                id,
                "TEST_COLOR_" + id,
                "Colors"
        );

        // when
        Dictionary saved = adapter.save(dictionary);

        // then
        assertThat(saved.id()).isEqualTo(id);
        assertThat(saved.code()).isEqualTo(dictionary.code());
        assertThat(saved.name()).isEqualTo(dictionary.name());

        assertThat(repository.findById(id)).isPresent();
    }

    @Test
    void shouldUpdateExistingDictionary() {
        // given
        UUID id = UUID.randomUUID();

        Dictionary original = new Dictionary(
                id,
                "TEST_SIZE_" + id,
                "Sizes"
        );

        adapter.save(original);

        Dictionary updated = new Dictionary(
                id,
                original.code(),
                "Updated sizes"
        );

        // when
        Dictionary result = adapter.save(updated);

        // then
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Updated sizes");

        assertThat(repository.findById(id))
                .isPresent()
                .get()
                .extracting(entity -> entity.getName())
                .isEqualTo("Updated sizes");
    }
}
