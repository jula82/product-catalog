package pl.jula.productcatalog.attribute.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.jula.productcatalog.attribute.domain.AttributeType;

import java.util.UUID;

public record CreateAttributeRequest(

        @NotBlank(message = "Attribute code cannot be empty")
        @Size(max = 100)
        String code,

        @NotBlank(message = "Attribute name cannot be empty")
        @Size(max = 150)
        String name,

        @NotNull(message = "Attribute type is required")
        AttributeType type,

        boolean required,

        boolean multiValue,

        UUID dictionaryId
) {
}