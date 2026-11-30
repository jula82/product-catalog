
package pl.jula.productcatalog.attribute.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

public record DictionaryValue(
        UUID id,
        UUID dictionaryId,
        String value,
        String normalizedValue
) {

    public DictionaryValue(
            UUID id,
            UUID dictionaryId,
            String value
    ) {
        this(
                id,
                dictionaryId,
                value,
                normalize(value)
        );
    }

    public DictionaryValue {
        if (id == null) {
            throw new IllegalArgumentException(
                    "Dictionary value ID cannot be null"
            );
        }

        if (dictionaryId == null) {
            throw new IllegalArgumentException(
                    "Dictionary ID cannot be null"
            );
        }

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Dictionary value cannot be empty"
            );
        }

        if (normalizedValue == null || normalizedValue.isBlank()) {
            throw new IllegalArgumentException(
                    "Normalized value cannot be empty"
            );
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "Dictionary value cannot be null"
            );
        }

        return Normalizer.normalize(
                        value.trim(),
                        Normalizer.Form.NFKC
                )
                .toLowerCase(Locale.ROOT);
    }
}
