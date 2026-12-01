
package pl.jula.productcatalog.product.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private static final int BULK_BATCH_SIZE = 500;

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
    public ProductPage<ProductListItem> search(
            ProductSearchCriteria criteria
    ) {
        ProductPage<Product> page = productStore.search(criteria);

        if (page.content().isEmpty()) {
            return new ProductPage<>(
                    List.of(),
                    page.page(),
                    page.size(),
                    page.totalElements(),
                    page.totalPages()
            );
        }

        Map<UUID, Category> categoriesById = new HashMap<>();

        for (Category category : categoryService.getAll()) {
            categoriesById.put(category.getId(), category);
        }

        Map<UUID, AttributeDefinition> attributesById = new HashMap<>();

        for (AttributeDefinition attribute : attributeService.getAll()) {
            attributesById.put(attribute.id(), attribute);
        }

        Map<UUID, CategoryMetadata> metadataByCategoryId = new HashMap<>();

        List<ProductListItem> content = page.content().stream()
                .map(product -> {
                    CategoryMetadata metadata = metadataByCategoryId.computeIfAbsent(
                            product.getCategoryId(),
                            categoryId -> buildCategoryMetadata(
                                    categoryId,
                                    categoriesById,
                                    attributesById
                            )
                    );

                    Set<UUID> filledAttributeIds = new HashSet<>();

                    for (ProductAttributeValue value : product.getAttributeValues()) {
                        AttributeDefinition attribute =
                                attributesById.get(value.attributeId());

                        if (attribute == null) {
                            continue;
                        }

                        boolean validValue = switch (attribute.type()) {
                            case TEXT -> value.textValue() != null
                                    && !value.textValue().isBlank();
                            case NUMBER -> value.numberValue() != null;
                            case BOOLEAN -> value.booleanValue() != null;
                            case DICTIONARY -> value.dictionaryValueId() != null;
                        };

                        if (validValue) {
                            filledAttributeIds.add(value.attributeId());
                        }
                    }

                    int completed = (int) metadata.requiredAttributeIds()
                            .stream()
                            .filter(filledAttributeIds::contains)
                            .count();

                    return new ProductListItem(
                            product,
                            metadata.path(),
                            completed,
                            metadata.requiredAttributeIds().size()
                    );
                })
                .toList();

        return new ProductPage<>(
                content,
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages()
        );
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

    /**
     * Updates a batch of explicitly selected products.
     * Each invocation runs in its own transaction.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int bulkUpdateSelectedBatch(
            List<UUID> productIds,
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        validateBulkRequest(attributeId, values);

        if (productIds == null || productIds.isEmpty()) {
            return 0;
        }

        List<Product> products = productStore.findAllByIds(
                productIds.stream().distinct().toList()
        );

        if (products.size() != productIds.stream().distinct().count()) {
            throw new ResourceNotFoundException(
                    "One or more selected products were not found"
            );
        }

        updateBulkProducts(products, attributeId, values);

        return products.size();
    }

    /**
     * Finds and updates the next batch matching the supplied filters.
     * The selection and update happen in the same transaction.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public BulkBatchResult bulkUpdateFilteredBatch(
            ProductSearchCriteria criteria,
            UUID lastId,
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        validateBulkRequest(attributeId, values);

        if (criteria == null) {
            throw new IllegalArgumentException(
                    "Bulk update filters cannot be null"
            );
        }

        if (attributeId.equals(criteria.attributeId())) {
            throw new IllegalArgumentException(
                    "Cannot filter by the same attribute that is being updated"
            );
        }

        List<Product> products = productStore.findNextBulkBatch(
                criteria,
                lastId,
                BULK_BATCH_SIZE
        );

        if (products.isEmpty()) {
            return new BulkBatchResult(0, lastId);
        }

        updateBulkProducts(products, attributeId, values);

        UUID nextLastId = products.get(products.size() - 1).getId();

        return new BulkBatchResult(
                products.size(),
                nextLastId
        );
    }

private void updateBulkProducts(
        List<Product> products,
        UUID attributeId,
        List<ProductAttributeValue> values
) {
    Map<UUID, Category> categoriesById = new HashMap<>();
    Map<UUID, Set<UUID>> effectiveAttributesByCategory = new HashMap<>();
    Map<UUID, Set<UUID>> requiredAttributesByCategory = new HashMap<>();
    Map<UUID, AttributeDefinition> attributesById = new HashMap<>();
    Map<UUID, DictionaryValue> dictionaryValuesById = new HashMap<>();

    for (Product product : products) {
        Category category = categoriesById.computeIfAbsent(
                product.getCategoryId(),
                categoryService::getById
        );

        Set<UUID> effectiveAttributeIds =
                effectiveAttributesByCategory.computeIfAbsent(
                        category.getId(),
                        categoryService::getEffectiveAttributeIds
                );

        validateBulkAttributeValues(
                category,
                attributeId,
                values,
                effectiveAttributeIds,
                attributesById,
                dictionaryValuesById
        );

        Set<UUID> requiredAttributeIds =
                requiredAttributesByCategory.computeIfAbsent(
                        category.getId(),
                        ignored -> getRequiredAttributeIds(
                                effectiveAttributeIds,
                                attributesById
                        )
                );

        List<ProductAttributeValue> mergedValues = new ArrayList<>();

        for (ProductAttributeValue existingValue : product.getAttributeValues()) {
            if (!existingValue.attributeId().equals(attributeId)) {
                mergedValues.add(existingValue);
            }
        }

        mergedValues.addAll(values);

        product.updateAttributeValues(
                mergedValues,
                requiredAttributeIds
        );
    }

    productStore.replaceAttributeValues(
            products.stream()
                    .map(Product::getId)
                    .toList(),
            attributeId,
            values
    );
}


    private void validateBulkRequest(
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        if (attributeId == null) {
            throw new IllegalArgumentException(
                    "Attribute ID cannot be null"
            );
        }

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(
                    "Bulk attribute values cannot be empty"
            );
        }

        for (ProductAttributeValue value : values) {
            if (value == null || !attributeId.equals(value.attributeId())) {
                throw new IllegalArgumentException(
                        "All values must belong to the selected attribute"
                );
            }
        }
    }

    
private void validateBulkAttributeValues(
        Category category,
        UUID attributeId,
        List<ProductAttributeValue> values,
        Set<UUID> effectiveAttributeIds,
        Map<UUID, AttributeDefinition> attributesById,
        Map<UUID, DictionaryValue> dictionaryValuesById
) {
    if (!effectiveAttributeIds.contains(attributeId)) {
        throw new IllegalArgumentException(
                "Attribute is not assigned to category: " + attributeId
        );
    }

    Map<UUID, Set<Integer>> positionsByAttribute = new HashMap<>();

    for (ProductAttributeValue value : values) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "Attribute value cannot be null"
            );
        }

        UUID valueAttributeId = value.attributeId();

        if (!effectiveAttributeIds.contains(valueAttributeId)) {
            throw new IllegalArgumentException(
                    "Attribute is not assigned to category: "
                            + valueAttributeId
            );
        }

        AttributeDefinition attribute = attributesById.computeIfAbsent(
                valueAttributeId,
                attributeService::getById
        );

        validateValueType(attribute, value);

        validateBulkDictionaryValue(
                attribute,
                value,
                dictionaryValuesById
        );

        Set<Integer> positions = positionsByAttribute.computeIfAbsent(
                valueAttributeId,
                ignored -> new HashSet<>()
        );

        if (!positions.add(value.position())) {
            throw new IllegalArgumentException(
                    "Duplicate attribute value position for attribute: "
                            + valueAttributeId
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


    private CategoryMetadata buildCategoryMetadata(
            UUID categoryId,
            Map<UUID, Category> categoriesById,
            Map<UUID, AttributeDefinition> attributesById
    ) {
        List<String> pathParts = new ArrayList<>();
        Set<UUID> effectiveAttributeIds = new HashSet<>();
        Set<UUID> visitedCategoryIds = new HashSet<>();

        Category current = categoriesById.get(categoryId);

        if (current == null) {
            throw new ResourceNotFoundException(
                    "Category not found: " + categoryId
            );
        }

        while (current != null) {
            if (!visitedCategoryIds.add(current.getId())) {
                throw new IllegalStateException(
                        "Cycle detected in category hierarchy: "
                                + current.getId()
                );
            }

            pathParts.add(current.getName());
            effectiveAttributeIds.addAll(current.getAttributeIds());

            UUID parentId = current.getParentId();

            current = parentId == null
                    ? null
                    : categoriesById.get(parentId);

            if (parentId != null && current == null) {
                throw new ResourceNotFoundException(
                        "Parent category not found: " + parentId
                );
            }
        }

        Collections.reverse(pathParts);

        Set<UUID> requiredAttributeIds = new HashSet<>();

        for (UUID attributeId : effectiveAttributeIds) {
            AttributeDefinition attribute = attributesById.get(attributeId);

            if (attribute == null) {
                throw new ResourceNotFoundException(
                        "Attribute not found: " + attributeId
                );
            }

            if (attribute.required()) {
                requiredAttributeIds.add(attributeId);
            }
        }

        return new CategoryMetadata(
                String.join(" / ", pathParts),
                Set.copyOf(requiredAttributeIds)
        );
    }


        private void validateBulkDictionaryValue(
                AttributeDefinition attribute,
                ProductAttributeValue value,
                Map<UUID, DictionaryValue> dictionaryValuesById
        ) {
        if (attribute.type() != AttributeType.DICTIONARY) {
                return;
        }

        UUID dictionaryValueId = value.dictionaryValueId();

        DictionaryValue dictionaryValue = dictionaryValuesById.get(
                dictionaryValueId
        );

        if (dictionaryValue == null) {
                dictionaryValue = dictionaryValueStore.findById(dictionaryValueId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Dictionary value not found: " + dictionaryValueId
                        ));

                dictionaryValuesById.put(dictionaryValueId, dictionaryValue);
        }

        if (!dictionaryValue.dictionaryId().equals(attribute.dictionaryId())) {
                throw new IllegalArgumentException(
                        "Dictionary value does not belong to attribute dictionary: "
                                + attribute.code()
                );
        }
        }

        private Set<UUID> getRequiredAttributeIds(
                Set<UUID> effectiveAttributeIds,
                Map<UUID, AttributeDefinition> attributesById
        ) {
        Set<UUID> requiredIds = new HashSet<>();

        for (UUID attributeId : effectiveAttributeIds) {
                AttributeDefinition attribute = attributesById.computeIfAbsent(
                        attributeId,
                        attributeService::getById
                );

                if (attribute.required()) {
                requiredIds.add(attributeId);
                }
        }

        return Set.copyOf(requiredIds);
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

    public record BulkBatchResult(
            int updatedCount,
            UUID lastId
    ) {
    }

    private record CategoryMetadata(
            String path,
            Set<UUID> requiredAttributeIds
    ) {
    }
}
