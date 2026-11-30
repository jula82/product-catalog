
package pl.jula.productcatalog.product.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pl.jula.productcatalog.attribute.application.AttributeService;
import pl.jula.productcatalog.attribute.application.port.out.DictionaryValueStore;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.domain.AttributeType;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;
import pl.jula.productcatalog.category.application.CategoryService;
import pl.jula.productcatalog.category.domain.Category;
import pl.jula.productcatalog.product.application.port.ProductStore;
import pl.jula.productcatalog.product.domain.Ean;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;
import pl.jula.productcatalog.product.domain.ProductStatus;
import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductStore productStore;
    private CategoryService categoryService;
    private AttributeService attributeService;
    private DictionaryValueStore dictionaryValueStore;

    private ProductService productService;

    private final UUID categoryId = UUID.randomUUID();
    private final UUID attributeId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();

    private final String ean = "5901234123457";

    @BeforeEach
    void setUp() {
        productStore = mock(ProductStore.class);
        categoryService = mock(CategoryService.class);
        attributeService = mock(AttributeService.class);
        dictionaryValueStore = mock(DictionaryValueStore.class);

        productService = new ProductService(
                productStore,
                categoryService,
                attributeService,
                dictionaryValueStore
        );
    }

    @Test
    void shouldCreateProductWithValidAttributeValues() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "color",
                "Color",
                AttributeType.TEXT,
                true,
                false,
                null
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);
        when(productStore.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product product = productService.create(
                ean,
                "Laptop",
                categoryId,
                List.of(ProductAttributeValue.text(attributeId, 0, "Black"))
        );

        assertEquals(ean, product.getEan().value());
        assertEquals("Laptop", product.getName());
        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertEquals(1, product.getAttributeValues().size());

        verify(productStore).save(any(Product.class));
    }

    @Test
    void shouldRejectDuplicateEan() {
        Product existing = new Product(
                productId,
                new Ean(ean),
                "Existing laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        when(productStore.findByEan(ean))
                .thenReturn(Optional.of(existing));

        assertThrows(
                IllegalStateException.class,
                () -> productService.create(
                        ean,
                        "Test product",
                        categoryId,
                        List.of()
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectAttributeNotAssignedToCategory() {
        Category category = mock(Category.class);

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of());

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(ProductAttributeValue.text(
                                attributeId,
                                0,
                                "Black"
                        ))
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectValueWithIncorrectAttributeType() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "price",
                "Price",
                AttributeType.NUMBER,
                false,
                false,
                null
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(ProductAttributeValue.text(
                                attributeId,
                                0,
                                "Expensive"
                        ))
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldActivateProductWithRequiredAttributes() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "color",
                "Color",
                AttributeType.TEXT,
                true,
                false,
                null
        );

        Product product = new Product(
                productId,
                new Ean(ean),
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of(ProductAttributeValue.text(attributeId, 0, "Black"))
        );

        when(productStore.findById(productId)).thenReturn(Optional.of(product));
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);
        when(productStore.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product activatedProduct = productService.activate(productId);

        assertEquals(ProductStatus.ACTIVE, activatedProduct.getStatus());
        verify(productStore).save(product);
    }

    @Test
    void shouldNotActivateProductWithoutRequiredAttributes() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "color",
                "Color",
                AttributeType.TEXT,
                true,
                false,
                null
        );

        Product product = new Product(
                productId,
                new Ean(ean),
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        when(productStore.findById(productId)).thenReturn(Optional.of(product));
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);

        assertThrows(IllegalStateException.class, () ->
                productService.activate(productId)
        );

        assertEquals(ProductStatus.DRAFT, product.getStatus());
        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectBlankTextAttributeValue() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "color",
                "Color",
                AttributeType.TEXT,
                false,
                false,
                null
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(ProductAttributeValue.text(
                                attributeId,
                                0,
                                "   "
                        ))
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectMultipleValuesForSingleValueAttribute() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "color",
                "Color",
                AttributeType.TEXT,
                false,
                false,
                null
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(
                                ProductAttributeValue.text(attributeId, 0, "Black"),
                                ProductAttributeValue.text(attributeId, 1, "White")
                        )
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectDuplicatePositionsForMultiValueAttribute() {
        Category category = mock(Category.class);

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "color",
                "Color",
                AttributeType.TEXT,
                false,
                true,
                null
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(
                                ProductAttributeValue.text(attributeId, 0, "Black"),
                                ProductAttributeValue.text(attributeId, 0, "White")
                        )
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectNullAttributeValuesList() {
        Category category = mock(Category.class);

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        null
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectDictionaryValueThatDoesNotExist() {
        Category category = mock(Category.class);

        UUID dictionaryId = UUID.randomUUID();
        UUID dictionaryValueId = UUID.randomUUID();

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "brand",
                "Brand",
                AttributeType.DICTIONARY,
                false,
                false,
                dictionaryId
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);
        when(dictionaryValueStore.findById(dictionaryValueId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(ProductAttributeValue.dictionary(
                                attributeId,
                                0,
                                dictionaryValueId
                        ))
                )
        );

        verify(productStore, never()).save(any());
    }

    @Test
    void shouldRejectDictionaryValueFromAnotherDictionary() {
        Category category = mock(Category.class);

        UUID dictionaryId = UUID.randomUUID();
        UUID anotherDictionaryId = UUID.randomUUID();
        UUID dictionaryValueId = UUID.randomUUID();

        AttributeDefinition attribute = new AttributeDefinition(
                attributeId,
                "brand",
                "Brand",
                AttributeType.DICTIONARY,
                false,
                false,
                dictionaryId
        );

        DictionaryValue dictionaryValue = new DictionaryValue(
                dictionaryValueId,
                anotherDictionaryId,
                "Samsung"
        );

        when(productStore.findByEan(ean)).thenReturn(Optional.empty());
        when(categoryService.getById(categoryId)).thenReturn(category);
        when(category.getAttributeIds()).thenReturn(Set.of(attributeId));
        when(attributeService.getById(attributeId)).thenReturn(attribute);
        when(dictionaryValueStore.findById(dictionaryValueId))
                .thenReturn(Optional.of(dictionaryValue));

        assertThrows(IllegalArgumentException.class, () ->
                productService.create(
                        ean,
                        "Laptop",
                        categoryId,
                        List.of(ProductAttributeValue.dictionary(
                                attributeId,
                                0,
                                dictionaryValueId
                        ))
                )
        );

        verify(productStore, never()).save(any());
    }

        @Test
    void shouldDeleteExistingProduct() {
        Product product = new Product(
                productId,
                new Ean(ean),
                "Laptop",
                categoryId,
                ProductStatus.DRAFT,
                List.of()
        );

        when(productStore.findById(productId))
                .thenReturn(Optional.of(product));

        productService.delete(productId);

        verify(productStore).deleteById(productId);
    }

    @Test
    void shouldNotDeleteProductThatDoesNotExist() {
        when(productStore.findById(productId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.delete(productId)
        );

        verify(productStore, never()).deleteById(any());
    }
}
