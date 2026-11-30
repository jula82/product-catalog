
package pl.jula.productcatalog.attribute.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AttributeDefinitionTest {

    @Test
    void shouldCreateTextAttribute() {
        UUID id = UUID.randomUUID();

        AttributeDefinition attribute = new AttributeDefinition(
                id,
                "BRAND",
                "Brand",
                AttributeType.TEXT,
                true,
                false,
                null
        );

        assertEquals(id, attribute.id());
        assertEquals("BRAND", attribute.code());
        assertEquals(AttributeType.TEXT, attribute.type());
        assertTrue(attribute.required());
        assertFalse(attribute.multiValue());
        assertNull(attribute.dictionaryId());
    }

    @Test
    void shouldCreateDictionaryAttribute() {
        UUID dictionaryId = UUID.randomUUID();

        AttributeDefinition attribute = new AttributeDefinition(
                UUID.randomUUID(),
                "COLOR",
                "Color",
                AttributeType.DICTIONARY,
                false,
                true,
                dictionaryId
        );

        assertEquals(dictionaryId, attribute.dictionaryId());
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () ->
                new AttributeDefinition(
                        null, "BRAND", "Brand",
                        AttributeType.TEXT, true, false, null
                )
        );
    }

    @Test
    void shouldRejectBlankCode() {
        assertThrows(IllegalArgumentException.class, () ->
                new AttributeDefinition(
                        UUID.randomUUID(), " ", "Brand",
                        AttributeType.TEXT, true, false, null
                )
        );
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () ->
                new AttributeDefinition(
                        UUID.randomUUID(), "BRAND", " ",
                        AttributeType.TEXT, true, false, null
                )
        );
    }

    @Test
    void shouldRejectNullType() {
        assertThrows(IllegalArgumentException.class, () ->
                new AttributeDefinition(
                        UUID.randomUUID(), "BRAND", "Brand",
                        null, true, false, null
                )
        );
    }

    @Test
    void shouldRejectDictionaryAttributeWithoutDictionaryId() {
        assertThrows(IllegalArgumentException.class, () ->
                new AttributeDefinition(
                        UUID.randomUUID(), "COLOR", "Color",
                        AttributeType.DICTIONARY, false, false, null
                )
        );
    }

    @Test
    void shouldRejectDictionaryIdForTextAttribute() {
        assertThrows(IllegalArgumentException.class, () ->
                new AttributeDefinition(
                        UUID.randomUUID(), "BRAND", "Brand",
                        AttributeType.TEXT, true, false, UUID.randomUUID()
                )
        );
    }
}
