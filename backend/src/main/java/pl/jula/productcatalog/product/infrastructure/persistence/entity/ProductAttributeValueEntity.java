
package pl.jula.productcatalog.product.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "product_attribute_values",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_product_attribute_position",
            columnNames = {"product_id", "attribute_id", "position"}
        )
    }
)
public class ProductAttributeValueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "attribute_id", nullable = false)
    private UUID attributeId;

    @Column(name = "text_value")
    private String textValue;

    @Column(name = "number_value", precision = 19, scale = 4)
    private BigDecimal numberValue;

    @Column(name = "boolean_value")
    private Boolean booleanValue;

    @Column(name = "dictionary_value_id")
    private UUID dictionaryValueId;

    @Column(nullable = false)
    private Integer position = 0;

    protected ProductAttributeValueEntity() {
    }

    public static ProductAttributeValueEntity create() {
        return new ProductAttributeValueEntity();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public UUID getAttributeId() {
        return attributeId;
    }

    public void setAttributeId(UUID attributeId) {
        this.attributeId = attributeId;
    }

    public String getTextValue() {
        return textValue;
    }

    public void setTextValue(String textValue) {
        this.textValue = textValue;
    }

    public BigDecimal getNumberValue() {
        return numberValue;
    }

    public void setNumberValue(BigDecimal numberValue) {
        this.numberValue = numberValue;
    }

    public Boolean getBooleanValue() {
        return booleanValue;
    }

    public void setBooleanValue(Boolean booleanValue) {
        this.booleanValue = booleanValue;
    }

    public UUID getDictionaryValueId() {
        return dictionaryValueId;
    }

    public void setDictionaryValueId(UUID dictionaryValueId) {
        this.dictionaryValueId = dictionaryValueId;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
