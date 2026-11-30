
package pl.jula.productcatalog.attribute.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;

import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "dictionary_values",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_dictionary_normalized_value",
                        columnNames = {"dictionary_id", "normalized_value"}
                )
        }
)
public class DictionaryValueEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "dictionary_id", nullable = false)
    private UUID dictionaryId;

    @Column(nullable = false, length = 255)
    private String value;

    @Column(name = "normalized_value", nullable = false, length = 255)
    private String normalizedValue;

    @Transient
    private boolean newEntity = true;

    public DictionaryValueEntity() {
        // Required by JPA
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    @PrePersist
    protected void onCreate() {
        // Lifecycle callback for new entities
    }

    @PostPersist
    @PostLoad
    protected void markNotNew() {
        newEntity = false;
    }

    public UUID getDictionaryId() {
        return dictionaryId;
    }

    public String getValue() {
        return value;
    }

    public String getNormalizedValue() {
        return normalizedValue;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setDictionaryId(UUID dictionaryId) {
        this.dictionaryId = dictionaryId;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setNormalizedValue(String normalizedValue) {
        this.normalizedValue = normalizedValue;
    }
}
