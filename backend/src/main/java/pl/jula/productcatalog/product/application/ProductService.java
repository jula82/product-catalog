
package pl.jula.productcatalog.product.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.attribute.application.AttributeService;
import pl.jula.productcatalog.attribute.application.port.out.DictionaryValueStore;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.domain.AttributeType;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;

import pl.jula.productcatalog.category.application.CategoryService;
import pl.jula.productcatalog.category.domain.Category;

import pl.jula.productcatalog.product.application.port.ProductStore;
import pl.jula.productcatalog.product.domain.Ean;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;
import pl.jula.productcatalog.product.domain.ProductStatus;

import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductStore productStore;
    private final CategoryService categoryService;
    private final AttributeService attributeService;
    private final DictionaryValueStore dictionaryValueStore;

    public ProductService(
            ProductStore productStore,
            CategoryService categoryService,
            AttributeService attributeService,
            DictionaryValueStore dictionaryValueStore
    ) {
        this.productStore = productStore;
        this.categoryService = categoryService;
        this.attributeService = attributeService;
        this.dictionaryValueStore = dictionaryValueStore;
    }

    public Product create(
            String ean,
            String name,
            UUID categoryId,
            List<ProductAttributeValue> attributeValues
    ) {
        if (productStore.findByEan(ean).isPresent()) {
            throw new IllegalStateException(
                    "Product with EAN already exists: " + ean
            );
        }

        Category category = categoryService.getById(categoryId);

        validateAttributeValues(category, attributeValues);

        Product product = new Product(
                UUID.randomUUID(),
                new Ean(ean),
                name,
                categoryId,
                ProductStatus.DRAFT,
                attributeValues
        );

        return productStore.save(product);
    }

    @Transactional(readOnly = true)
    public Product getById(UUID id) {
        return productStore.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found: " + id
                ));
    }

    @Transactional(readOnly = true)
    public Product getByEan(String ean) {
        return productStore.findByEan(ean)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with EAN: " + ean
                ));
    }

    @Transactional(readOnly = true)
    public List<Product> getAll() {
        return productStore.findAll();
    }

    @Transactional(readOnly = true)
    public ProductPage<Product> search(ProductSearchCriteria criteria) {
        return productStore.search(criteria);
    }

    public Product rename(UUID id, String newName) {
        Product product = getById(id);
        product.rename(newName);

        return productStore.save(product);
    }

    public Product updateAttributeValues(
            UUID productId,
            List<ProductAttributeValue> newValues
    ) {
        Product product = getById(productId);
        Category category = categoryService.getById(product.getCategoryId());

        validateAttributeValues(category, newValues);

        Set<UUID> requiredAttributeIds =
                getRequiredAttributeIds(category);

        product.updateAttributeValues(
                newValues,
                requiredAttributeIds
        );

        return productStore.save(product);
    }

    public Product changeCategory(
            UUID productId,
            UUID newCategoryId,
            List<ProductAttributeValue> newValues
    ) {
        Product product = getById(productId);
        Category newCategory = categoryService.getById(newCategoryId);

        validateAttributeValues(newCategory, newValues);

        Set<UUID> requiredAttributeIds =
                getRequiredAttributeIds(newCategory);

        product.changeCategory(
                newCategoryId,
                newValues,
                requiredAttributeIds
        );

        return productStore.save(product);
    }

    public Product activate(UUID productId) {
        Product product = getById(productId);
        Category category = categoryService.getById(product.getCategoryId());

        Set<UUID> requiredAttributeIds =
                getRequiredAttributeIds(category);

        product.activate(requiredAttributeIds);

        return productStore.save(product);
    }

    public void delete(UUID productId) {
        getById(productId);
        productStore.deleteById(productId);
    }

    private void validateAttributeValues(
            Category category,
            List<ProductAttributeValue> values
    ) {
        if (values == null) {
            throw new IllegalArgumentException(
                    "Attribute values cannot be null"
            );
        }

        Set<UUID> allowedAttributeIds =
                categoryService.getEffectiveAttributeIds(category.getId());

        Map<UUID, Set<Integer>> positionsByAttribute = new HashMap<>();

        for (ProductAttributeValue value : values) {
            if (value == null) {
                throw new IllegalArgumentException(
                        "Attribute value cannot be null"
                );
            }

            UUID attributeId = value.attributeId();

            if (!allowedAttributeIds.contains(attributeId)) {
                throw new IllegalArgumentException(
                        "Attribute is not assigned to category: " + attributeId
                );
            }

            AttributeDefinition attribute =
                    attributeService.getById(attributeId);

            validateValueType(attribute, value);
            validateDictionaryValue(attribute, value);

            Set<Integer> positions = positionsByAttribute.computeIfAbsent(
                    attributeId,
                    ignored -> new HashSet<>()
            );

            if (!positions.add(value.position())) {
                throw new IllegalArgumentException(
                        "Duplicate attribute value position for attribute: "
                                + attributeId
                );
            }

            if (!attribute.multiValue() && positions.size() > 1) {
                throw new IllegalArgumentException(
                        "Attribute does not support multiple values: "
                                + attribute.code()
                );
            }
        }
    }

    private void validateValueType(
            AttributeDefinition attribute,
            ProductAttributeValue value
    ) {
        boolean valid = switch (attribute.type()) {
            case TEXT -> value.textValue() != null
                    && !value.textValue().isBlank();
            case NUMBER -> value.numberValue() != null;
            case BOOLEAN -> value.booleanValue() != null;
            case DICTIONARY -> value.dictionaryValueId() != null;
        };

        if (!valid) {
            throw new IllegalArgumentException(
                    "Value type does not match attribute type: "
                            + attribute.code()
            );
        }
    }

    private void validateDictionaryValue(
            AttributeDefinition attribute,
            ProductAttributeValue value
    ) {
        if (attribute.type() != AttributeType.DICTIONARY) {
            return;
        }

        DictionaryValue dictionaryValue = dictionaryValueStore
                .findById(value.dictionaryValueId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dictionary value not found: "
                                + value.dictionaryValueId()
                ));

        if (!dictionaryValue.dictionaryId().equals(attribute.dictionaryId())) {
            throw new IllegalArgumentException(
                    "Dictionary value does not belong to attribute dictionary: "
                            + attribute.code()
            );
        }
    }

    private Set<UUID> getRequiredAttributeIds(Category category) {
        Set<UUID> requiredIds = new HashSet<>();

        Set<UUID> effectiveAttributeIds =
                categoryService.getEffectiveAttributeIds(category.getId());

        for (UUID attributeId : effectiveAttributeIds) {
            AttributeDefinition attribute =
                    attributeService.getById(attributeId);

            if (attribute.required()) {
                requiredIds.add(attributeId);
            }
        }

        return Set.copyOf(requiredIds);
    }
}
