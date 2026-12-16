package com.klu.ecommerce.service;

import com.klu.ecommerce.dto.CategoryForm;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.exception.ResourceNotFoundException;
import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.repository.CategoryRepository;
import com.klu.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Category> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı (ID: " + id + ")"));
    }

    @Transactional
    public Category saveCategory(CategoryForm form) {
        String trimmedName = form.getName().trim();
        Category category;
        if (form.getId() != null) {
            category = getCategoryById(form.getId());
            categoryRepository.findByNameIgnoreCase(trimmedName).ifPresent(existing -> {
                if (!existing.getId().equals(category.getId())) {
                    throw new BusinessRuleException("Bu isimde başka bir kategori zaten mevcut: " + trimmedName);
                }
            });
        } else {
            if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
                throw new BusinessRuleException("Bu kategori zaten mevcut: " + trimmedName);
            }
            category = new Category();
        }
        category.setName(trimmedName);
        category.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        category.setActive(form.isActive());
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        long productCount = productRepository.countByCategoryId(id);
        if (productCount > 0) {
            throw new BusinessRuleException(String.format(
                    "'%s' kategorisine bağlı %d adet ürün bulunduğu için silinemez. Önce ürünleri taşıyın veya kategoriyi pasife alın.",
                    category.getName(), productCount));
        }
        categoryRepository.delete(category);
    }
}
