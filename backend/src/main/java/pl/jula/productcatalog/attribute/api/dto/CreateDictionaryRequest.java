package pl.jula.productcatalog.attribute.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDictionaryRequest(

        @NotBlank(message = "Dictionary code cannot be empty")
        @Size(max = 100)
        String code,

        @NotBlank(message = "Dictionary name cannot be empty")
        @Size(max = 150)
        String name
) {
}