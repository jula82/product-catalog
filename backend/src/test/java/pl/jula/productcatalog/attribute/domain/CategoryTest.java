
package pl.jula.productcatalog.category.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void shouldCreateRootCategory() {
        UUID id = UUID.randomUUID();

        Category category = new Category(
                id,
                "Books",
                null,
                Set.of()
        );

        assertEquals(id, category.getId());
        assertEquals("Books", category.getName());
        assertNull(category.getParentId());
    }

    @Test
    void shouldNotAllowCategoryToBeItsOwnParent() {
        UUID id = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Category(id, "Books", id, Set.of())
        );
    }

    @Test
    void shouldAssignAttributeToCategory() {
        Category category = new Category(
                UUID.randomUUID(),
                "Books",
                null,
                Set.of()
        );

        UUID attributeId = UUID.randomUUID();

        category.assignAttribute(attributeId);

        assertTrue(category.getAttributeIds().contains(attributeId));
    }

    @Test
    void shouldRemoveAttributeFromCategory() {
        UUID attributeId = UUID.randomUUID();

        Category category = new Category(
                UUID.randomUUID(),
                "Books",
                null,
                Set.of(attributeId)
        );

        category.removeAttribute(attributeId);

        assertFalse(category.getAttributeIds().contains(attributeId));
    }

    @Test
    void shouldNotAllowEmptyCategoryName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Category(
                        UUID.randomUUID(),
                        " ",
                        null,
                        Set.of()
                )
        );
    }
}
