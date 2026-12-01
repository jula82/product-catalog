
package pl.jula.productcatalog.product.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pl.jula.productcatalog.product.api.dto.ChangeProductCategoryRequest;
import pl.jula.productcatalog.product.api.dto.CreateProductRequest;
import pl.jula.productcatalog.product.api.dto.ProductResponse;
import pl.jula.productcatalog.product.api.dto.RenameProductRequest;
import pl.jula.productcatalog.product.api.dto.UpdateProductAttributeValuesRequest;
import pl.jula.productcatalog.product.api.mapper.ProductApiMapper;
import pl.jula.productcatalog.product.application.ProductListItem;
import pl.jula.productcatalog.product.application.ProductPage;
import pl.jula.productcatalog.product.application.ProductSearchCriteria;
import pl.jula.productcatalog.product.application.ProductService;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductStatus;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ProductApiMapper mapper;

    public ProductController(
            ProductService productService,
            ProductApiMapper mapper
    ) {
        this.productService = productService;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(
            @Valid @RequestBody CreateProductRequest request
    ) {
        Product product = productService.create(
                request.ean(),
                request.name(),
                request.categoryId(),
                mapper.toDomainValues(request.attributeValues())
        );

        return mapper.toResponse(product);
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(productService.getById(id));
    }

    @GetMapping
    public ProductPage<ProductResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) UUID attributeId,
            @RequestParam(required = false) UUID dictionaryValueId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                query,
                categoryId,
                status,
                attributeId,
                dictionaryValueId,
                page,
                size,
                sortBy,
                direction
        );

        ProductPage<ProductListItem> result =
                productService.search(criteria);

        List<ProductResponse> content = result.content()
                .stream()
                .map(item -> mapper.toResponse(
                        item.product(),
                        item.categoryPath(),
                        item.completedRequiredAttributes(),
                        item.totalRequiredAttributes()
                ))
                .toList();

        return new ProductPage<>(
                content,
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        );
    }

    @GetMapping("/ean/{ean}")
    public ProductResponse getByEan(@PathVariable String ean) {
        return mapper.toResponse(productService.getByEan(ean));
    }

    @PatchMapping("/{id}/name")
    public ProductResponse rename(
            @PathVariable UUID id,
            @Valid @RequestBody RenameProductRequest request
    ) {
        return mapper.toResponse(
                productService.rename(id, request.name())
        );
    }

    @PutMapping("/{id}/attributes")
    public ProductResponse updateAttributeValues(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductAttributeValuesRequest request
    ) {
        return mapper.toResponse(
                productService.updateAttributeValues(
                        id,
                        mapper.toDomainValues(request.attributeValues())
                )
        );
    }

    @PatchMapping("/{id}/category")
    public ProductResponse changeCategory(
            @PathVariable UUID id,
            @Valid @RequestBody ChangeProductCategoryRequest request
    ) {
        return mapper.toResponse(
                productService.changeCategory(
                        id,
                        request.categoryId(),
                        mapper.toDomainValues(request.attributeValues())
                )
        );
    }

    @PostMapping("/{id}/activate")
    public ProductResponse activate(@PathVariable UUID id) {
        return mapper.toResponse(productService.activate(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        productService.delete(id);
    }
}
