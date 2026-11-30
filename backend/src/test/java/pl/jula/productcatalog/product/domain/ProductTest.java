
package pl.jula.productcatalog.product.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private final UUID productId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final Ean ean = new Ean("5901234123457");

    @Test
    void shouldCreateProduct() {
        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        assertEquals(productId, product.getId());
        assertEquals(ean, product.getEan());
        assertEquals("Laptop", product.getName());
        assertEquals(categoryId, product.getCategoryId());
        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertTrue(product.getAttributeValues().isEmpty());
        assertNotNull(product.getModifiedAt());
    }

    @Test
    void shouldNotCreateProductWithoutName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        productId,
                        ean,
                        " ",
                        categoryId,
                        ProductStatus.DRAFT,
                        List.of()
                )
        );
    }

    @Test
    void shouldNotActivateProductWithMissingRequiredAttribute() {
        UUID requiredAttributeId = UUID.randomUUID();

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        Instant originalModifiedAt = product.getModifiedAt();

        assertThrows(IllegalStateException.class, () ->
                product.activate(Set.of(requiredAttributeId))
        );

        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertEquals(originalModifiedAt, product.getModifiedAt());
    }

    @Test
    void shouldActivateProductWithRequiredAttributes() {
        UUID requiredAttributeId = UUID.randomUUID();

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of(
                        ProductAttributeValue.text(
                                requiredAttributeId,
                                0,
                                "Black"
                        )
                )
        );

        product.activate(Set.of(requiredAttributeId));

        assertEquals(ProductStatus.ACTIVE, product.getStatus());
    }

    @Test
    void shouldNotActivateProductTwice() {
        UUID requiredAttributeId = UUID.randomUUID();

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of(
                        ProductAttributeValue.text(
                                requiredAttributeId,
                                0,
                                "Black"
                        )
                )
        );

        product.activate(Set.of(requiredAttributeId));
        Instant originalModifiedAt = product.getModifiedAt();

        assertThrows(IllegalStateException.class, () ->
                product.activate(Set.of(requiredAttributeId))
        );

        assertEquals(ProductStatus.ACTIVE, product.getStatus());
        assertEquals(originalModifiedAt, product.getModifiedAt());
    }

    @Test
    void shouldNotRemoveRequiredAttributeFromActiveProduct() {
        UUID requiredAttributeId = UUID.randomUUID();

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of(
                        ProductAttributeValue.text(
                                requiredAttributeId,
                                0,
                                "Black"
                        )
                )
        );

        product.activate(Set.of(requiredAttributeId));

        assertThrows(IllegalStateException.class, () ->
                product.updateAttributeValues(
                        List.of(),
                        Set.of(requiredAttributeId)
                )
        );

        assertEquals(ProductStatus.ACTIVE, product.getStatus());
        assertTrue(product.getAttributeValues().stream()
                .anyMatch(value ->
                        value.attributeId().equals(requiredAttributeId)
                ));
    }

    @Test
    void shouldNotChangeCategoryWhenRequiredAttributesAreMissing() {
        UUID requiredAttributeId = UUID.randomUUID();
        UUID newCategoryId = UUID.randomUUID();

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of(
                        ProductAttributeValue.text(
                                requiredAttributeId,
                                0,
                                "Black"
                        )
                )
        );

        product.activate(Set.of(requiredAttributeId));
        Instant originalModifiedAt = product.getModifiedAt();

        assertThrows(IllegalStateException.class, () ->
                product.changeCategory(
                        newCategoryId,
                        List.of(),
                        Set.of(requiredAttributeId)
                )
        );

        assertEquals(categoryId, product.getCategoryId());
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
        assertEquals(1, product.getAttributeValues().size());
        assertEquals(originalModifiedAt, product.getModifiedAt());
    }

    @Test
    void shouldRestoreProductWithOriginalModifiedAt() {
        Instant modifiedAt = Instant.parse("2026-11-30T14:00:00Z");

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.ACTIVE,
                List.of(),
                modifiedAt
        );

        assertEquals(modifiedAt, product.getModifiedAt());
    }


    @Test
    void shouldNotCreateProductWithoutId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        null,
                        ean,
                        "Laptop",
                        categoryId,
                        ProductStatus.DRAFT,
                        List.of()
                )
        );
    }

    @Test
    void shouldNotCreateProductWithoutEan() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        productId,
                        null,
                        "Laptop",
                        categoryId,
                        ProductStatus.DRAFT,
                        List.of()
                )
        );
    }

    @Test
    void shouldNotCreateProductWithoutCategory() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        productId,
                        ean,
                        "Laptop",
                        null,
                        ProductStatus.DRAFT,
                        List.of()
                )
        );
    }

    @Test
    void shouldNotCreateProductWithNullAttributeValues() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        productId,
                        ean,
                        "Laptop",
                        categoryId,
                        ProductStatus.DRAFT,
                        null
                )
        );
    }

    @Test
    void shouldRejectNullRequiredAttributeIds() {
        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        assertThrows(IllegalArgumentException.class, () ->
                product.activate(null)
        );

        assertEquals(ProductStatus.DRAFT, product.getStatus());
    }

    @Test
    void shouldRenameProduct() {
        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        product.rename("Gaming Laptop");

        assertEquals("Gaming Laptop", product.getName());
    }

    @Test
    void shouldNotRenameProductWithBlankName() {
        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        Instant originalModifiedAt = product.getModifiedAt();

        assertThrows(IllegalArgumentException.class, () ->
                product.rename(" ")
        );

        assertEquals("Laptop", product.getName());
        assertEquals(originalModifiedAt, product.getModifiedAt());
    }

    @Test
    void shouldChangeCategory() {
        UUID newCategoryId = UUID.randomUUID();

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        product.changeCategory(newCategoryId, List.of(), Set.of());

        assertEquals(newCategoryId, product.getCategoryId());
    }

    @Test
    void shouldReturnUnmodifiableAttributeValues() {
        ProductAttributeValue value = ProductAttributeValue.text(
                UUID.randomUUID(),
                0,
                "Black"
        );

        Product product = new Product(
                productId,
                ean,
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of(value)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> product.getAttributeValues().add(
                        ProductAttributeValue.text(
                                UUID.randomUUID(),
                                0,
                                "Silver"
                        )
                )
        );
    }

}
