
package pl.jula.productcatalog.product.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductAttributeValueTest {

    @Test
    void shouldCreateTextValue() {
        UUID attributeId = UUID.randomUUID();

        ProductAttributeValue value = ProductAttributeValue.text(
                attributeId, 0, "Samsung"
        );

        assertEquals(attributeId, value.attributeId());
        assertEquals(0, value.position());
        assertEquals("Samsung", value.textValue());
        assertNull(value.numberValue());
        assertNull(value.booleanValue());
        assertNull(value.dictionaryValueId());
    }

    @Test
    void shouldCreateNumberValue() {
        BigDecimal number = new BigDecimal("199.99");

        ProductAttributeValue value = ProductAttributeValue.number(
                UUID.randomUUID(), 0, number
        );

        assertEquals(number, value.numberValue());
    }

    @Test
    void shouldCreateBooleanValue() {
        ProductAttributeValue value = ProductAttributeValue.bool(
                UUID.randomUUID(), 0, true
        );

        assertEquals(Boolean.TRUE, value.booleanValue());
    }

    @Test
    void shouldCreateDictionaryValue() {
        UUID dictionaryValueId = UUID.randomUUID();

        ProductAttributeValue value = ProductAttributeValue.dictionary(
                UUID.randomUUID(), 0, dictionaryValueId
        );

        assertEquals(dictionaryValueId, value.dictionaryValueId());
    }

    @Test
    void shouldRejectNullAttributeId() {
        assertThrows(IllegalArgumentException.class, () ->
                ProductAttributeValue.text(null, 0, "Samsung")
        );
    }

    @Test
    void shouldRejectNegativePosition() {
        assertThrows(IllegalArgumentException.class, () ->
                ProductAttributeValue.text(
                        UUID.randomUUID(), -1, "Samsung"
                )
        );
    }

    @Test
    void shouldRejectWhenNoValueIsProvided() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductAttributeValue(
                        UUID.randomUUID(), 0,
                        null, null, null, null
                )
        );
    }

    @Test
    void shouldRejectWhenMultipleValuesAreProvided() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductAttributeValue(
                        UUID.randomUUID(), 0,
                        "Samsung", new BigDecimal("199.99"),
                        null, null
                )
        );
    }

    @Test
    void shouldAllowFalseAsBooleanValue() {
        ProductAttributeValue value = ProductAttributeValue.bool(
                UUID.randomUUID(), 0, false
        );

        assertEquals(Boolean.FALSE, value.booleanValue());
    }
}
