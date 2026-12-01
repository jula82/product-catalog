
package pl.jula.productcatalog.product.api.mapper;

import org.springframework.stereotype.Component;

import pl.jula.productcatalog.product.api.dto.ProductAttributeValueRequest;
import pl.jula.productcatalog.product.api.dto.ProductAttributeValueResponse;
import pl.jula.productcatalog.product.api.dto.ProductResponse;
import pl.jula.productcatalog.product.domain.Ean;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;

import java.util.List;

@Component
public class ProductApiMapper {

    public List<ProductAttributeValue> toDomainValues(
            List<ProductAttributeValueRequest> requests
    ) {
        return requests.stream()
                .map(this::toDomainValue)
                .toList();
    }

    private ProductAttributeValue toDomainValue(
            ProductAttributeValueRequest request
    ) {
        return new ProductAttributeValue(
                request.attributeId(),
                request.position(),
                request.textValue(),
                request.numberValue(),
                request.booleanValue(),
                request.dictionaryValueId()
        );
    }

    public ProductResponse toResponse(Product product) {
        return toResponse(product, null, 0, 0);
    }

    public ProductResponse toResponse(
            Product product,
            String categoryPath,
            int completedRequiredAttributes,
            int totalRequiredAttributes
    ) {
        return new ProductResponse(
                product.getId(),
                product.getEan().value(),
                product.getName(),
                product.getCategoryId(),
                categoryPath,
                product.getStatus(),
                completedRequiredAttributes,
                totalRequiredAttributes,
                product.getAttributeValues().stream()
                        .map(this::toResponse)
                        .toList(),
                product.getModifiedAt()
        );
    }

    private ProductAttributeValueResponse toResponse(
            ProductAttributeValue value
    ) {
        return new ProductAttributeValueResponse(
                value.attributeId(),
                value.position(),
                value.textValue(),
                value.numberValue(),
                value.booleanValue(),
                value.dictionaryValueId()
        );
    }
}
