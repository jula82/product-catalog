
package pl.jula.productcatalog.attribute.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DictionaryValueTest {

    @Test
    void shouldNormalizeValue() {
        DictionaryValue value = new DictionaryValue(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "  ÉLECTRONICS  "
        );

        assertEquals("électronics", value.normalizedValue());
    }

    @Test
    void shouldNormalizeUnicodeCompatibilityCharacters() {
        DictionaryValue value = new DictionaryValue(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "ＡＢＣ"
        );

        assertEquals("abc", value.normalizedValue());
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () ->
                new DictionaryValue(
                        null,
                        UUID.randomUUID(),
                        "Red"
                )
        );
    }

    @Test
    void shouldRejectNullDictionaryId() {
        assertThrows(IllegalArgumentException.class, () ->
                new DictionaryValue(
                        UUID.randomUUID(),
                        null,
                        "Red"
                )
        );
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(IllegalArgumentException.class, () ->
                new DictionaryValue(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        null
                )
        );
    }

    @Test
    void shouldRejectBlankValue() {
        assertThrows(IllegalArgumentException.class, () ->
                new DictionaryValue(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "   "
                )
        );
    }
}