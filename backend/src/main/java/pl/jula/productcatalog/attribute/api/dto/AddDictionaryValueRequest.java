package pl.jula.productcatalog.attribute.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddDictionaryValueRequest(

        @NotBlank(message = "Dictionary value cannot be empty")
        @Size(max = 255, message = "Dictionary value cannot exceed 255 characters")
        String value
) {
}