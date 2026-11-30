
package pl.jula.productcatalog.product.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameProductRequest(

        @NotBlank
        @Size(max = 255)
        String name

) {
}
