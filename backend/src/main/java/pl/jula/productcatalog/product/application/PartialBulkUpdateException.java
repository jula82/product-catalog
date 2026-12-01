
package pl.jula.productcatalog.product.application;

public class PartialBulkUpdateException extends RuntimeException {

    private final int updatedCount;

    public PartialBulkUpdateException(
            int updatedCount,
            Throwable cause
    ) {
        super("Bulk update partially completed.", cause);
        this.updatedCount = updatedCount;
    }

    public int getUpdatedCount() {
        return updatedCount;
    }
}
