
package pl.jula.productcatalog.product.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import pl.jula.productcatalog.attribute.application.AttributeService;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.domain.AttributeType;
import pl.jula.productcatalog.category.application.CategoryService;
import pl.jula.productcatalog.category.domain.Category;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;
import pl.jula.productcatalog.product.domain.ProductStatus;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;
import pl.jula.productcatalog.product.infrastructure.persistence.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BulkProductUpdateServiceIntegrationTest {

    @Autowired
    private BulkProductUpdateService bulkProductUpdateService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AttributeService attributeService;

    @Autowired
    private ProductRepository productRepository;

    private final List<UUID> createdProductIds = new ArrayList<>();

    private UUID categoryId;
    private UUID brandAttributeId;
    private UUID warrantyAttributeId;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();

        Category category = categoryService.create(
                "Bulk test category " + suffix,
                null
        );

        categoryId = category.getId();

        AttributeDefinition brand = attributeService.create(
                "BULK_BRAND_" + suffix,
                "Bulk test brand " + suffix,
                AttributeType.TEXT,
                false,
                false,
                null
        );

        AttributeDefinition warranty = attributeService.create(
                "BULK_WARRANTY_" + suffix,
                "Bulk test warranty " + suffix,
                AttributeType.TEXT,
                false,
                false,
                null
        );

        brandAttributeId = brand.id();
        warrantyAttributeId = warranty.id();

        categoryService.assignAttribute(categoryId, brandAttributeId);
        categoryService.assignAttribute(categoryId, warrantyAttributeId);
    }

    @AfterEach
    void cleanUp() {
        for (UUID productId : createdProductIds) {
            productService.delete(productId);
        }
    }

    @Test
    void shouldUpdateSelectedProductsAndPreserveOtherAttributes() throws InterruptedException {
        // given
        Product first = createProduct(
                "Product one",
                "Old brand",
                "24 months"
        );

        Product second = createProduct(
                "Product two",
                "Old brand",
                "36 months"
        );

        ProductEntity firstBefore = productRepository.findById(first.getId())
                .orElseThrow();

        ProductEntity secondBefore = productRepository.findById(second.getId())
                .orElseThrow();

        long firstVersionBefore = firstBefore.getVersion();
        long secondVersionBefore = secondBefore.getVersion();

        // Ensure the timestamp difference is observable.
        Thread.sleep(10);

        List<ProductAttributeValue> replacementValues = List.of(
                ProductAttributeValue.text(
                        brandAttributeId,
                        0,
                        "Updated brand"
                )
        );

        // when
        int updatedCount = bulkProductUpdateService.updateSelected(
                List.of(first.getId(), second.getId()),
                brandAttributeId,
                replacementValues
        );

        // then
        assertThat(updatedCount).isEqualTo(2);

        Product updatedFirst = productService.getById(first.getId());
        Product updatedSecond = productService.getById(second.getId());

        assertThat(updatedFirst.getAttributeValues())
                .contains(
                        ProductAttributeValue.text(
                                brandAttributeId,
                                0,
                                "Updated brand"
                        )
                )
                .contains(
                        ProductAttributeValue.text(
                                warrantyAttributeId,
                                0,
                                "24 months"
                        )
                );

        assertThat(updatedSecond.getAttributeValues())
                .contains(
                        ProductAttributeValue.text(
                                brandAttributeId,
                                0,
                                "Updated brand"
                        )
                )
                .contains(
                        ProductAttributeValue.text(
                                warrantyAttributeId,
                                0,
                                "36 months"
                        )
                );

        ProductEntity firstAfter = productRepository.findById(first.getId())
                .orElseThrow();

        ProductEntity secondAfter = productRepository.findById(second.getId())
                .orElseThrow();

        assertThat(firstAfter.getVersion()).isGreaterThan(firstVersionBefore);
        assertThat(secondAfter.getVersion()).isGreaterThan(secondVersionBefore);

        assertThat(firstAfter.getUpdatedAt())
                .isAfter(firstBefore.getUpdatedAt());

        assertThat(secondAfter.getUpdatedAt())
                .isAfter(secondBefore.getUpdatedAt());
    }

    @Test
    void shouldUpdateAllProductsMatchingFilters() {
        // given
        Product first = createProduct(
                "Filtered product one",
                "Old brand",
                "12 months"
        );

        Product second = createProduct(
                "Filtered product two",
                "Old brand",
                "24 months"
        );

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null,
                categoryId,
                ProductStatus.DRAFT,
                null,
                null,
                0,
                100,
                "updatedAt",
                "DESC"
        );

        List<ProductAttributeValue> replacementValues = List.of(
                ProductAttributeValue.text(
                        brandAttributeId,
                        0,
                        "Filtered brand"
                )
        );

        // when
        int updatedCount = bulkProductUpdateService.updateFiltered(
                criteria,
                brandAttributeId,
                replacementValues
        );

        // then
        assertThat(updatedCount).isEqualTo(2);

        for (UUID productId : List.of(first.getId(), second.getId())) {
            Product updated = productService.getById(productId);

            assertThat(updated.getAttributeValues())
                    .contains(
                            ProductAttributeValue.text(
                                    brandAttributeId,
                                    0,
                                    "Filtered brand"
                            )
                    );
        }

        assertThat(productService.getById(first.getId()).getAttributeValues())
                .contains(
                        ProductAttributeValue.text(
                                warrantyAttributeId,
                                0,
                                "12 months"
                        )
                );

        assertThat(productService.getById(second.getId()).getAttributeValues())
                .contains(
                        ProductAttributeValue.text(
                                warrantyAttributeId,
                                0,
                                "24 months"
                        )
                );
    }


    @Test
    void shouldUpdateProductsAcrossMultipleBatches() {
        // given
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < 501; i++) {
            products.add(createProduct(
                    "Batch product " + i,
                    "Old brand",
                    "24 months"
            ));
        }

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null,
                categoryId,
                ProductStatus.DRAFT,
                null,
                null,
                0,
                100,
                "updatedAt",
                "DESC"
        );

        List<ProductAttributeValue> replacementValues = List.of(
                ProductAttributeValue.text(
                        brandAttributeId,
                        0,
                        "Batch updated brand"
                )
        );

        // when
        int updatedCount = bulkProductUpdateService.updateFiltered(
                criteria,
                brandAttributeId,
                replacementValues
        );

        // then
        assertThat(updatedCount).isEqualTo(501);

        Product first = productService.getById(products.get(0).getId());
        Product last = productService.getById(products.get(500).getId());

        assertThat(first.getAttributeValues())
                .contains(ProductAttributeValue.text(
                        brandAttributeId, 0, "Batch updated brand"
                ));

        assertThat(last.getAttributeValues())
                .contains(ProductAttributeValue.text(
                        brandAttributeId, 0, "Batch updated brand"
                ));

        assertThat(first.getAttributeValues())
                .contains(ProductAttributeValue.text(
                        warrantyAttributeId, 0, "24 months"
                ));
    }


    private Product createProduct(
            String name,
            String brand,
            String warranty
    ) {
        Product product = productService.create(
                generateEan(),
                name,
                categoryId,
                List.of(
                        ProductAttributeValue.text(
                                brandAttributeId,
                                0,
                                brand
                        ),
                        ProductAttributeValue.text(
                                warrantyAttributeId,
                                0,
                                warranty
                        )
                )
        );

        createdProductIds.add(product.getId());

        return product;
    }

    private String generateEan() {
        long prefix = ThreadLocalRandom.current()
                .nextLong(1_000_000_000_000L);

        String firstTwelveDigits = String.format("%012d", prefix);

        int sum = 0;

        for (int i = 0; i < firstTwelveDigits.length(); i++) {
            int digit = Character.digit(firstTwelveDigits.charAt(i), 10);

            sum += digit * (i % 2 == 0 ? 1 : 3);
        }

        int checksum = (10 - sum % 10) % 10;

        return firstTwelveDigits + checksum;
    }
}
