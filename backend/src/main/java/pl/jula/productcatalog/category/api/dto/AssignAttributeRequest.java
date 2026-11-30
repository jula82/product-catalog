package pl.jula.productcatalog.category.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignAttributeRequest(

        @NotNull(message = "Attribute ID cannot be null")
        UUID attributeId
) {
}