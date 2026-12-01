
package pl.jula.productcatalog.product.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.jula.productcatalog.product.domain.ProductAttributeValue;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BulkProductUpdateServiceTest {

    @Mock
    private ProductService productService;

    private BulkProductUpdateService bulkProductUpdateService;

    private UUID attributeId;
    private List<ProductAttributeValue> values;

    @BeforeEach
    void setUp() {
        bulkProductUpdateService =
                new BulkProductUpdateService(productService);

        attributeId = UUID.randomUUID();

        values = List.of(
                ProductAttributeValue.text(
                        attributeId,
                        0,
                        "Updated value"
                )
        );
    }

    @Test
    void shouldReportPartialSuccessWhenSelectedBatchFails() {
        // given
        List<UUID> productIds = IntStream.range(0, 501)
                .mapToObj(index -> UUID.randomUUID())
                .toList();

        RuntimeException failure =
                new RuntimeException("Database failure");

        when(productService.bulkUpdateSelectedBatch(
                productIds.subList(0, 500),
                attributeId,
                values
        )).thenReturn(500);

        when(productService.bulkUpdateSelectedBatch(
                productIds.subList(500, 501),
                attributeId,
                values
        )).thenThrow(failure);

        // when / then
        assertThatThrownBy(() ->
                bulkProductUpdateService.updateSelected(
                        productIds,
                        attributeId,
                        values
                )
        )
                .isInstanceOf(PartialBulkUpdateException.class)
                .hasMessage("Bulk update partially completed.")
                .satisfies(exception -> {
                    PartialBulkUpdateException partial =
                            (PartialBulkUpdateException) exception;

                    assertThat(partial.getUpdatedCount()).isEqualTo(500);
                    assertThat(partial.getCause()).isSameAs(failure);
                });

        verify(productService, times(2))
                .bulkUpdateSelectedBatch(
                        anyList(),
                        eq(attributeId),
                        eq(values)
                );
    }

    @Test
    void shouldReportPartialSuccessWhenFilteredBatchFails() {
        // given
        UUID firstBatchLastId = UUID.randomUUID();

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null,
                UUID.randomUUID(),
                null,
                null,
                null,
                0,
                100,
                "updatedAt",
                "DESC"
        );

        RuntimeException failure =
                new RuntimeException("Database failure");

        when(productService.bulkUpdateFilteredBatch(
                criteria,
                null,
                attributeId,
                values
        )).thenReturn(
                new ProductService.BulkBatchResult(
                        500,
                        firstBatchLastId
                )
        );

        when(productService.bulkUpdateFilteredBatch(
                criteria,
                firstBatchLastId,
                attributeId,
                values
        )).thenThrow(failure);

        // when / then
        assertThatThrownBy(() ->
                bulkProductUpdateService.updateFiltered(
                        criteria,
                        attributeId,
                        values
                )
        )
                .isInstanceOf(PartialBulkUpdateException.class)
                .hasMessage("Bulk update partially completed.")
                .satisfies(exception -> {
                    PartialBulkUpdateException partial =
                            (PartialBulkUpdateException) exception;

                    assertThat(partial.getUpdatedCount()).isEqualTo(500);
                    assertThat(partial.getCause()).isSameAs(failure);
                });

        verify(productService, times(2))
                .bulkUpdateFilteredBatch(
                        eq(criteria),
                        any(),
                        eq(attributeId),
                        eq(values)
                );
    }

    @Test
    void shouldPropagateOriginalExceptionWhenFirstSelectedBatchFails() {
        // given
        List<UUID> productIds = List.of(UUID.randomUUID());

        RuntimeException failure =
                new RuntimeException("Database failure");

        when(productService.bulkUpdateSelectedBatch(
                productIds,
                attributeId,
                values
        )).thenThrow(failure);

        // when / then
        assertThatThrownBy(() ->
                bulkProductUpdateService.updateSelected(
                        productIds,
                        attributeId,
                        values
                )
        ).isSameAs(failure);
    }
}
