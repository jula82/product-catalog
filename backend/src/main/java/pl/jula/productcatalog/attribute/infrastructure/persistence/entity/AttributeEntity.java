
package pl.jula.productcatalog.attribute.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import pl.jula.productcatalog.attribute.domain.AttributeType;

import java.util.UUID;

@Entity
@Table(name = "attributes")
public class AttributeEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttributeType type;

    @Column(nullable = false)
    private boolean required;

    @Column(name = "multi_valued", nullable = false)
    private boolean multiValue;

    @Column(name = "dictionary_id")
    private UUID dictionaryId;

    public AttributeEntity() {
        // Required by JPA
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public AttributeType getType() {
        return type;
    }

    public boolean isRequired() {
        return required;
    }

    public boolean isMultiValue() {
        return multiValue;
    }

    public UUID getDictionaryId() {
        return dictionaryId;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(AttributeType type) {
        this.type = type;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public void setMultiValue(boolean multiValue) {
        this.multiValue = multiValue;
    }

    public void setDictionaryId(UUID dictionaryId) {
        this.dictionaryId = dictionaryId;
    }
}
