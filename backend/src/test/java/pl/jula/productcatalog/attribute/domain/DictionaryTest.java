
package pl.jula.productcatalog.attribute.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DictionaryTest {

    @Test
    void shouldCreateDictionary() {
        UUID id = UUID.randomUUID();

        Dictionary dictionary = new Dictionary(
                id,
                "COLORS",
                "Colors"
        );

        assertEquals(id, dictionary.id());
        assertEquals("COLORS", dictionary.code());
        assertEquals("Colors", dictionary.name());
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Dictionary(null, "COLORS", "Colors")
        );
    }

    @Test
    void shouldRejectNullCode() {
        assertThrows(IllegalArgumentException.class, () ->
                new Dictionary(UUID.randomUUID(), null, "Colors")
        );
    }

    @Test
    void shouldRejectBlankCode() {
        assertThrows(IllegalArgumentException.class, () ->
                new Dictionary(UUID.randomUUID(), "  ", "Colors")
        );
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Dictionary(UUID.randomUUID(), "COLORS", null)
        );
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Dictionary(UUID.randomUUID(), "COLORS", "  ")
        );
    }
}
