
package pl.jula.productcatalog.category.domain;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CategoryDomainTest {

    @Test
    void shouldCreateCategory() {
        UUID id = UUID.randomUUID();
        UUID attributeId = UUID.randomUUID();

        Category category = new Category(
                id,
                "Electronics",
                null,
                Set.of(attributeId)
        );

        assertEquals(id, category.getId());
        assertEquals("Electronics", category.getName());
        assertNull(category.getParentId());
        assertEquals(Set.of(attributeId), category.getAttributeIds());
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Category(null, "Electronics", null, Set.of())
        );
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Category(UUID.randomUUID(), " ", null, Set.of())
        );
    }

    @Test
    void shouldRejectItselfAsParent() {
        UUID id = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Category(id, "Electronics", id, Set.of())
        );
    }

    @Test
    void shouldRenameCategory() {
        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of()
        );

        category.rename("Accessories");

        assertEquals("Accessories", category.getName());
    }

    @Test
    void shouldRejectBlankNameWhenRenaming() {
        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> category.rename(" ")
        );

        assertEquals("Electronics", category.getName());
    }

    @Test
    void shouldChangeParent() {
        UUID parentId = UUID.randomUUID();

        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of()
        );

        category.changeParent(parentId);

        assertEquals(parentId, category.getParentId());
    }

    @Test
    void shouldRejectItselfAsNewParent() {
        UUID id = UUID.randomUUID();

        Category category = new Category(
                id, "Electronics", null, Set.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> category.changeParent(id)
        );

        assertNull(category.getParentId());
    }

    @Test
    void shouldAssignAttribute() {
        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of()
        );

        UUID attributeId = UUID.randomUUID();

        category.assignAttribute(attributeId);

        assertTrue(category.getAttributeIds().contains(attributeId));
    }

    @Test
    void shouldNotDuplicateAssignedAttribute() {
        UUID attributeId = UUID.randomUUID();

        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of()
        );

        category.assignAttribute(attributeId);
        category.assignAttribute(attributeId);

        assertEquals(1, category.getAttributeIds().size());
    }

    @Test
    void shouldRejectNullAttributeId() {
        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> category.assignAttribute(null)
        );
    }

    @Test
    void shouldRemoveAttribute() {
        UUID attributeId = UUID.randomUUID();

        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of(attributeId)
        );

        category.removeAttribute(attributeId);

        assertTrue(category.getAttributeIds().isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableAttributeIds() {
        UUID attributeId = UUID.randomUUID();

        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, Set.of(attributeId)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> category.getAttributeIds().add(UUID.randomUUID())
        );
    }

    @Test
    void shouldCopyAttributeIdsInConstructor() {
        Set<UUID> attributes = new HashSet<>();
        UUID attributeId = UUID.randomUUID();
        attributes.add(attributeId);

        Category category = new Category(
                UUID.randomUUID(), "Electronics", null, attributes
        );

        attributes.clear();

        assertEquals(Set.of(attributeId), category.getAttributeIds());
    }
}
