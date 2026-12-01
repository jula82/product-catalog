
package pl.jula.productcatalog.product.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pl.jula.productcatalog.product.domain.ProductAttributeValue;
import pl.jula.productcatalog.product.api.mapper.ProductApiMapper;
import pl.jula.productcatalog.product.application.BulkProductUpdateService;
import pl.jula.productcatalog.product.application.ProductListItem;
import pl.jula.productcatalog.product.application.ProductPage;
import pl.jula.productcatalog.product.application.ProductSearchCriteria;
import pl.jula.productcatalog.product.application.ProductService;
import pl.jula.productcatalog.product.domain.Ean;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(ProductApiMapper.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private BulkProductUpdateService bulkProductUpdateService;

    private UUID productId;
    private UUID categoryId;
    private Product product;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        categoryId = UUID.randomUUID();

        product = new Product(
                productId,
                new Ean("5901234123457"),
                "Samsung Galaxy S25",
                categoryId,
                ProductStatus.DRAFT,
                List.of(),
                Instant.parse("2026-11-30T12:00:00Z")
        );
    }

    private ProductListItem productListItem() {
        return new ProductListItem(
                product,
                "Electronics / Smartphones",
                0,
                2
        );
    }

    @Test
    void shouldCreateProduct() throws Exception {
        when(productService.create(
                anyString(),
                anyString(),
                any(UUID.class),
                anyList()
        )).thenReturn(product);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ean": "5901234123457",
                                  "name": "Samsung Galaxy S25",
                                  "categoryId": "%s",
                                  "attributeValues": []
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.ean").value("5901234123457"))
                .andExpect(jsonPath("$.name").value("Samsung Galaxy S25"))
                .andExpect(jsonPath("$.categoryId").value(categoryId.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.attributeValues").isArray());

        verify(productService).create(
                eq("5901234123457"),
                eq("Samsung Galaxy S25"),
                eq(categoryId),
                anyList()
        );
    }

    @Test
    void shouldReturnProductById() throws Exception {
        when(productService.getById(productId)).thenReturn(product);

        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.name").value("Samsung Galaxy S25"))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        verify(productService).getById(productId);
    }

    @Test
    void shouldReturnProductByEan() throws Exception {
        when(productService.getByEan("5901234123457")).thenReturn(product);

        mockMvc.perform(get("/api/products/ean/5901234123457"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ean").value("5901234123457"))
                .andExpect(jsonPath("$.name").value("Samsung Galaxy S25"));

        verify(productService).getByEan("5901234123457");
    }

    @Test
    void shouldReturnPaginatedProducts() throws Exception {
        ProductPage<ProductListItem> productPage = new ProductPage<>(
                List.of(productListItem()),
                0,
                20,
                1,
                1
        );

        when(productService.search(any(ProductSearchCriteria.class)))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Samsung Galaxy S25"))
                .andExpect(jsonPath("$.content[0].categoryPath")
                        .value("Electronics / Smartphones"))
                .andExpect(jsonPath("$.content[0].completedRequiredAttributes")
                        .value(0))
                .andExpect(jsonPath("$.content[0].totalRequiredAttributes")
                        .value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));

        verify(productService).search(any(ProductSearchCriteria.class));
    }

    @Test
    void shouldSearchProductsWithQueryAndPagination() throws Exception {
        ProductPage<ProductListItem> productPage = new ProductPage<>(
                List.of(productListItem()),
                1,
                10,
                11,
                2
        );

        when(productService.search(any(ProductSearchCriteria.class)))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products")
                        .param("query", "Samsung")
                        .param("page", "1")
                        .param("size", "10")
                        .param("sortBy", "name")
                        .param("direction", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));

        verify(productService).search(argThat(criteria ->
                "Samsung".equals(criteria.query())
                        && criteria.page() == 1
                        && criteria.size() == 10
                        && "name".equals(criteria.sortBy())
                        && "ASC".equals(criteria.direction())
        ));
    }

    @Test
    void shouldRenameProduct() throws Exception {
        Product renamedProduct = new Product(
                productId,
                new Ean("5901234123457"),
                "Samsung Galaxy S25 Ultra",
                categoryId,
                ProductStatus.DRAFT,
                List.of(),
                Instant.parse("2026-11-30T12:30:00Z")
        );

        when(productService.rename(productId, "Samsung Galaxy S25 Ultra"))
                .thenReturn(renamedProduct);

        mockMvc.perform(patch("/api/products/{id}/name", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Samsung Galaxy S25 Ultra"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Samsung Galaxy S25 Ultra"));

        verify(productService).rename(productId, "Samsung Galaxy S25 Ultra");
    }

    @Test
    void shouldRejectProductWithBlankName() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ean": "5901234123457",
                                  "name": "   ",
                                  "categoryId": "%s",
                                  "attributeValues": []
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void shouldDeleteProduct() throws Exception {
        doNothing().when(productService).delete(productId);

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(productService).delete(productId);
    }

    @Test
        void shouldBulkUpdateSelectedProducts() throws Exception {
        UUID attributeId = UUID.randomUUID();
        UUID firstProductId = UUID.randomUUID();
        UUID secondProductId = UUID.randomUUID();

        when(bulkProductUpdateService.updateSelected(
                anyList(),
                eq(attributeId),
                anyList()
        )).thenReturn(2);

        mockMvc.perform(post("/api/products/bulk-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "selectionMode": "SELECTED",
                                "productIds": [
                                        "%s",
                                        "%s"
                                ],
                                "attributeId": "%s",
                                "values": [
                                        {
                                        "attributeId": "%s",
                                        "position": 0,
                                        "textValue": "Samsung",
                                        "numberValue": null,
                                        "booleanValue": null,
                                        "dictionaryValueId": null
                                        }
                                ]
                                }
                                """.formatted(
                                firstProductId,
                                secondProductId,
                                attributeId,
                                attributeId
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedCount").value(2));

        verify(bulkProductUpdateService).updateSelected(
                argThat(ids ->
                        ids.size() == 2
                                && ids.contains(firstProductId)
                                && ids.contains(secondProductId)
                ),
                eq(attributeId),
                argThat(values ->
                        values.size() == 1
                                && values.get(0).attributeId().equals(attributeId)
                                && "Samsung".equals(values.get(0).textValue())
                )
        );

        verify(bulkProductUpdateService, never())
                .updateFiltered(any(), any(), anyList());
        }

        @Test
        void shouldBulkUpdateFilteredProducts() throws Exception {
        UUID attributeId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();

        when(bulkProductUpdateService.updateFiltered(
                any(ProductSearchCriteria.class),
                eq(attributeId),
                anyList()
        )).thenReturn(5);

        mockMvc.perform(post("/api/products/bulk-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "selectionMode": "FILTERED",
                                "filters": {
                                        "query": "Samsung",
                                        "categoryId": "%s",
                                        "status": "DRAFT",
                                        "attributeId": null,
                                        "dictionaryValueId": null
                                },
                                "attributeId": "%s",
                                "values": [
                                        {
                                        "attributeId": "%s",
                                        "position": 0,
                                        "textValue": "Samsung",
                                        "numberValue": null,
                                        "booleanValue": null,
                                        "dictionaryValueId": null
                                        }
                                ]
                                }
                                """.formatted(
                                categoryId,
                                attributeId,
                                attributeId
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedCount").value(5));

        verify(bulkProductUpdateService).updateFiltered(
                argThat(criteria ->
                        "Samsung".equals(criteria.query())
                                && categoryId.equals(criteria.categoryId())
                                && criteria.status() == ProductStatus.DRAFT
                ),
                eq(attributeId),
                argThat(values ->
                        values.size() == 1
                                && values.get(0).attributeId().equals(attributeId)
                                && "Samsung".equals(values.get(0).textValue())
                )
        );

        verify(bulkProductUpdateService, never())
                .updateSelected(anyList(), any(), anyList());
        }
}
