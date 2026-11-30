
package pl.jula.productcatalog.product.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import pl.jula.productcatalog.product.domain.Ean;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductAttributeValueEntity;

import java.util.List;

@Component
public class ProductMapper {

    public Product toDomain(
            ProductEntity entity,
            List<ProductAttributeValueEntity> valueEntities
    ) {
        List<ProductAttributeValue> values = valueEntities.stream()
                .map(this::toDomain)
                .toList();

        return new Product(
                entity.getId(),
                new Ean(entity.getEan()),
                entity.getName(),
                entity.getCategoryId(),
                entity.getStatus(),
                values,
                entity.getUpdatedAt()
        );
    }

    public ProductAttributeValue toDomain(ProductAttributeValueEntity entity) {
        return new ProductAttributeValue(
                entity.getAttributeId(),
                entity.getPosition(),
                entity.getTextValue(),
                entity.getNumberValue(),
                entity.getBooleanValue(),
                entity.getDictionaryValueId()
        );
    }

    public ProductEntity toEntity(Product product) {
        ProductEntity entity = ProductEntity.create();

        entity.setId(product.getId());
        entity.setEan(product.getEan().value());
        entity.setName(product.getName());
        entity.setCategoryId(product.getCategoryId());
        entity.setStatus(product.getStatus());

        return entity;
    }

    public ProductAttributeValueEntity toEntity(
            ProductAttributeValue value,
            java.util.UUID productId
    ) {
        ProductAttributeValueEntity entity = ProductAttributeValueEntity.create();

        entity.setProductId(productId);
        entity.setAttributeId(value.attributeId());
        entity.setPosition(value.position());
        entity.setTextValue(value.textValue());
        entity.setNumberValue(value.numberValue());
        entity.setBooleanValue(value.booleanValue());
        entity.setDictionaryValueId(value.dictionaryValueId());

        return entity;
    }
}
