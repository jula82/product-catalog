package pl.jula.productcatalog.category.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameCategoryRequest(

        @NotBlank(message = "Category name cannot be empty")
        @Size(max = 150, message = "Category name cannot exceed 150 characters")
        String name
) {
}