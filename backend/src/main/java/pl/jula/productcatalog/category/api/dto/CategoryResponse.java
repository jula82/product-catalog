
package pl.jula.productcatalog.category.api.dto;

import java.util.Set;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        UUID parentId,
        Set<UUID> attributeIds
) {
}
