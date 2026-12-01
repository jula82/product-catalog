
package pl.jula.productcatalog.product.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.product.application.ProductPage;
import pl.jula.productcatalog.product.application.ProductSearchCriteria;
import pl.jula.productcatalog.product.application.port.ProductStore;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.domain.ProductAttributeValue;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductAttributeValueEntity;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;
import pl.jula.productcatalog.product.infrastructure.persistence.mapper.ProductMapper;
import pl.jula.productcatalog.product.infrastructure.persistence.repository.ProductAttributeValueRepository;
import pl.jula.productcatalog.product.infrastructure.persistence.repository.ProductRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@Transactional
public class ProductPersistenceAdapter implements ProductStore {

    private final ProductRepository productRepository;
    private final ProductAttributeValueRepository valueRepository;
    private final ProductMapper productMapper;
    private final EntityManager entityManager;

    public ProductPersistenceAdapter(
            ProductRepository productRepository,
            ProductAttributeValueRepository valueRepository,
            ProductMapper productMapper,
            EntityManager entityManager
    ) {
        this.productRepository = productRepository;
        this.valueRepository = valueRepository;
        this.productMapper = productMapper;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return productRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Optional<Product> findByEan(String ean) {
        return productRepository.findByEan(ean)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAllByIds(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<UUID> distinctIds = ids.stream()
                .distinct()
                .toList();

        List<ProductEntity> entities =
                productRepository.findAllById(distinctIds);

        if (entities.isEmpty()) {
            return List.of();
        }

        List<UUID> productIds = entities.stream()
                .map(ProductEntity::getId)
                .toList();

        List<ProductAttributeValueEntity> allValues =
                valueRepository.findAllByProductIdIn(productIds);

        Map<UUID, List<ProductAttributeValueEntity>> valuesByProductId =
                allValues.stream()
                        .collect(Collectors.groupingBy(
                                ProductAttributeValueEntity::getProductId
                        ));

        return entities.stream()
                .map(entity -> productMapper.toDomain(
                        entity,
                        valuesByProductId.getOrDefault(
                                entity.getId(),
                                List.of()
                        )
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductPage<Product> search(ProductSearchCriteria criteria) {
        String query = normalizeQuery(criteria.query());

        PageRequest pageRequest = PageRequest.of(
                criteria.page(),
                criteria.size()
        );

        Page<ProductEntity> productPage = productRepository.search(
                query,
                criteria.categoryId(),
                criteria.status() == null
                        ? null
                        : criteria.status().name(),
                criteria.attributeId(),
                criteria.dictionaryValueId(),
                criteria.sortBy(),
                criteria.direction(),
                pageRequest
        );

        List<UUID> productIds = productPage.getContent()
                .stream()
                .map(ProductEntity::getId)
                .toList();

        List<ProductAttributeValueEntity> allValues =
                productIds.isEmpty()
                        ? List.of()
                        : valueRepository.findAllByProductIdIn(productIds);

        Map<UUID, List<ProductAttributeValueEntity>> valuesByProductId =
                allValues.stream()
                        .collect(Collectors.groupingBy(
                                ProductAttributeValueEntity::getProductId
                        ));

        List<Product> products = productPage.getContent()
                .stream()
                .map(entity -> productMapper.toDomain(
                        entity,
                        valuesByProductId.getOrDefault(
                                entity.getId(),
                                List.of()
                        )
                ))
                .toList();

        return new ProductPage<>(
                products,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findNextBulkBatch(
            ProductSearchCriteria criteria,
            UUID lastId,
            int batchSize
    ) {
        if (batchSize < 1 || batchSize > 1000) {
            throw new IllegalArgumentException(
                    "Bulk batch size must be between 1 and 1000"
            );
        }

        String query = normalizeQuery(criteria.query());

        List<ProductEntity> entities =
                productRepository.findNextBulkBatch(
                        query,
                        criteria.categoryId(),
                        criteria.status() == null
                                ? null
                                : criteria.status().name(),
                        criteria.attributeId(),
                        criteria.dictionaryValueId(),
                        lastId,
                        batchSize
                );

        if (entities.isEmpty()) {
            return List.of();
        }

        List<UUID> productIds = entities.stream()
                .map(ProductEntity::getId)
                .toList();

        List<ProductAttributeValueEntity> allValues =
                valueRepository.findAllByProductIdIn(productIds);

        Map<UUID, List<ProductAttributeValueEntity>> valuesByProductId =
                allValues.stream()
                        .collect(Collectors.groupingBy(
                                ProductAttributeValueEntity::getProductId
                        ));

        return entities.stream()
                .map(entity -> productMapper.toDomain(
                        entity,
                        valuesByProductId.getOrDefault(
                                entity.getId(),
                                List.of()
                        )
                ))
                .toList();
    }

    @Override
    public Product save(Product product) {
        Optional<ProductEntity> existingEntity =
                productRepository.findById(product.getId());

        ProductEntity entity;

        if (existingEntity.isPresent()) {
            entity = existingEntity.get();

            entity.setEan(product.getEan().value());
            entity.setName(product.getName());
            entity.setCategoryId(product.getCategoryId());
            entity.setStatus(product.getStatus());
        } else {
            entity = productMapper.toEntity(product);
            entityManager.persist(entity);
        }

        valueRepository.deleteAllByProductId(entity.getId());
        valueRepository.flush();

        List<ProductAttributeValueEntity> values =
                product.getAttributeValues()
                        .stream()
                        .map(value -> productMapper.toEntity(
                                value,
                                entity.getId()
                        ))
                        .toList();

        valueRepository.saveAll(values);

        return toDomain(entity);
    }

    @Override
    public void replaceAttributeValues(
            List<UUID> productIds,
            UUID attributeId,
            List<ProductAttributeValue> values
    ) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }

        List<UUID> distinctIds = productIds.stream()
                .distinct()
                .toList();

        List<ProductEntity> products =
                productRepository.findAllById(distinctIds);

        if (products.size() != distinctIds.size()) {
            throw new IllegalArgumentException(
                    "One or more products do not exist"
            );
        }

        // Mark every product as modified.
        // Hibernate will update updatedAt and increment @Version.
        products.forEach(ProductEntity::markModified);

        // Flush entity changes first to enforce optimistic locking.
        productRepository.flush();

        // Remove only values belonging to the selected attribute.
        valueRepository.deleteAllByProductIdsAndAttributeId(
                distinctIds,
                attributeId
        );

        valueRepository.flush();

        // Insert replacement values for every product.
        List<ProductAttributeValueEntity> newValues =
                products.stream()
                        .flatMap(product -> values.stream()
                                .map(value -> productMapper.toEntity(
                                        value,
                                        product.getId()
                                )))
                        .toList();

        valueRepository.saveAll(newValues);
        valueRepository.flush();
    }

    @Override
    public void deleteById(UUID id) {
        valueRepository.deleteAllByProductId(id);
        productRepository.deleteById(id);
    }

    private Product toDomain(ProductEntity entity) {
        List<ProductAttributeValueEntity> values =
                valueRepository.findAllByProductId(entity.getId());

        return productMapper.toDomain(entity, values);
    }

    private String normalizeQuery(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }

        return query.trim();
    }
}
