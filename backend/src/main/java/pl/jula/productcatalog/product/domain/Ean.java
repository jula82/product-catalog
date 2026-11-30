
package pl.jula.productcatalog.product.domain;

import java.util.Objects;

public record Ean(String value) {

    public Ean {
        Objects.requireNonNull(value, "EAN cannot be null");

        if (!value.matches("\\d{8}|\\d{13}")) {
            throw new IllegalArgumentException(
                    "EAN must contain 8 or 13 digits"
            );
        }

        if (!hasValidChecksum(value)) {
            throw new IllegalArgumentException(
                    "EAN has an invalid checksum"
            );
        }
    }

    private static boolean hasValidChecksum(String ean) {
        int sum = 0;

        for (int i = 0; i < ean.length() - 1; i++) {
            int digit = Character.getNumericValue(ean.charAt(i));

            int weight = i % 2 == 0 ? 1 : 3;

            sum += digit * weight;
        }

        int expectedCheckDigit = (10 - sum % 10) % 10;

        int actualCheckDigit =
                Character.getNumericValue(ean.charAt(ean.length() - 1));

        return expectedCheckDigit == actualCheckDigit;
    }
}
