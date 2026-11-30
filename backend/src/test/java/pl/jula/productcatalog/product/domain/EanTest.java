
package pl.jula.productcatalog.product.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EanTest {

    @Test
    void shouldAcceptValidEan13() {
        Ean ean = new Ean("5901234123457");

        assertEquals("5901234123457", ean.value());
    }

    @Test
    void shouldAcceptValidEan8() {
        Ean ean = new Ean("96385074");

        assertEquals("96385074", ean.value());
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(
                NullPointerException.class,
                () -> new Ean(null)
        );
    }

    @Test
    void shouldRejectInvalidLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Ean("123456")
        );
    }

    @Test
    void shouldRejectLetters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Ean("59012341234AB")
        );
    }

    @Test
    void shouldRejectInvalidEan13Checksum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Ean("5901234123458")
        );
    }

    @Test
    void shouldRejectInvalidEan8Checksum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Ean("96385075")
        );
    }
}
