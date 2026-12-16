package com.klu.ecommerce.repository;

import com.klu.ecommerce.model.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCase(String sku);
    long countByCategoryId(Long categoryId);
    List<Product> findByStockQuantityLessThanEqualOrderByStockQuantityAsc(int threshold);

    /**
     * Eşzamanlı sipariş / stok iadesi işlemlerinde stok yarışını önlemek için
     * satır düzeyinde PESSIMISTIC_WRITE (SELECT ... FOR UPDATE) kilidi uygular.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
