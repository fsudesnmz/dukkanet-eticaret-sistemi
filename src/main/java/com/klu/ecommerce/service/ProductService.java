package com.klu.ecommerce.service;

import com.klu.ecommerce.dto.ProductForm;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.exception.ResourceNotFoundException;
import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.pattern.builder.ProductFilterCriteria;
import com.klu.ecommerce.repository.ProductRepository;
import com.klu.ecommerce.repository.spec.ProductSpecifications;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public List<Product> searchProducts(ProductFilterCriteria criteria) {
        return productRepository.findAll(
                ProductSpecifications.fromCriteria(criteria),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı (ID: " + id + ")"));
    }

    @Transactional(readOnly = true)
    public Product getActiveProductById(Long id) {
        Product product = getProductById(id);
        if (!product.isActive() || !product.getCategory().isActive()) {
            throw new ResourceNotFoundException("Bu ürün şu anda satışa kapalıdır.");
        }
        Hibernate.initialize(product.getReviews());
        return product;
    }

    @Transactional
    public Product saveProduct(ProductForm form) {
        Category category = categoryService.getCategoryById(form.getCategoryId());
        String sku = form.getSku().trim().toUpperCase();

        Product product;
        if (form.getId() != null) {
            product = getProductById(form.getId());
            productRepository.findBySkuIgnoreCase(sku).ifPresent(existing -> {
                if (!existing.getId().equals(product.getId())) {
                    throw new BusinessRuleException("Bu SKU kodu başka bir ürüne aittir: " + sku);
                }
            });
        } else {
            if (productRepository.existsBySkuIgnoreCase(sku)) {
                throw new BusinessRuleException("Bu SKU kodu zaten kayıtlı: " + sku);
            }
            product = new Product();
        }

        product.setName(form.getName().trim());
        product.setSku(sku);
        product.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        product.setPrice(form.getPrice());
        product.setStockQuantity(form.getStockQuantity());
        product.setCategory(category);
        product.setActive(form.isActive());
        product.setImageUrl(form.getImageUrl() != null && !form.getImageUrl().isBlank()
                ? form.getImageUrl().trim()
                : "https://placehold.co/600x400/1e293b/f8fafc?text=" + sku);

        return productRepository.save(product);
    }

    @Transactional
    public void toggleActiveStatus(Long productId) {
        Product product = getProductById(productId);
        product.setActive(!product.isActive());
        productRepository.save(product);
    }

    @Transactional
    public void updateStock(Long productId, int newStock) {
        if (newStock < 0) {
            throw new BusinessRuleException("Stok miktarı negatif olamaz.");
        }
        Product product = getProductById(productId);
        product.setStockQuantity(newStock);
        productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        Product product = getProductById(productId);
        try {
            productRepository.delete(product);
            productRepository.flush();
        } catch (Exception ex) {
            throw new BusinessRuleException(
                    "Bu ürün geçmiş siparişlerde veya sepetlerde yer aldığı için silinemez. Bunun yerine ürünü 'Pasif' duruma getirebilirsiniz.");
        }
    }
}
