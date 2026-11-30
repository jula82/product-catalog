
package pl.jula.productcatalog.category.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.jula.productcatalog.category.api.dto.AssignAttributeRequest;
import pl.jula.productcatalog.category.api.dto.CategoryResponse;
import pl.jula.productcatalog.category.api.dto.CreateCategoryRequest;
import pl.jula.productcatalog.category.api.dto.RenameCategoryRequest;
import pl.jula.productcatalog.category.api.mapper.CategoryApiMapper;
import pl.jula.productcatalog.category.application.CategoryService;
import pl.jula.productcatalog.category.domain.Category;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryApiMapper mapper;

    public CategoryController(
            CategoryService categoryService,
            CategoryApiMapper mapper
    ) {
        this.categoryService = categoryService;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(
            @Valid @RequestBody CreateCategoryRequest request
    ) {
        Category category = categoryService.create(
                request.name(),
                request.parentId()
        );

        return mapper.toResponse(category);
    }

    @GetMapping("/{id}")
    public CategoryResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(categoryService.getById(id));
    }

    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PatchMapping("/{id}/name")
    public CategoryResponse rename(
            @PathVariable UUID id,
            @Valid @RequestBody RenameCategoryRequest request
    ) {
        return mapper.toResponse(
                categoryService.rename(id, request.name())
        );
    }

    @PostMapping("/{id}/attributes")
    public CategoryResponse assignAttribute(
            @PathVariable UUID id,
            @Valid @RequestBody AssignAttributeRequest request
    ) {
        categoryService.assignAttribute(id, request.attributeId());

        return mapper.toResponse(categoryService.getById(id));
    }
}
