
package pl.jula.productcatalog.product.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.jula.productcatalog.product.application.port.ProductStore;
import pl.jula.productcatalog.product.domain.Product;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductAttributeValueEntity;
import pl.jula.productcatalog.product.infrastructure.persistence.entity.ProductEntity;
import pl.jula.productcatalog.product.infrastructure.persistence.mapper.ProductMapper;
import pl.jula.productcatalog.product.infrastructure.persistence.repository.ProductAttributeValueRepository;
import pl.jula.productcatalog.product.infrastructure.persistence.repository.ProductRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
                        .map(value -> productMapper.toEntity(value, entity.getId()))
                        .toList();

        valueRepository.saveAll(values);

        return toDomain(entity);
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
}
