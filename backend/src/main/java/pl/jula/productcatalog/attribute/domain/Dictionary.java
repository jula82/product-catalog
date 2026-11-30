
package pl.jula.productcatalog.attribute.domain;

import java.util.UUID;

public record Dictionary(
        UUID id,
        String code,
        String name
) {

    public Dictionary {
        if (id == null) {
            throw new IllegalArgumentException(
                    "Dictionary ID cannot be null"
            );
        }

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Dictionary code cannot be empty"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Dictionary name cannot be empty"
            );
        }
    }
}
