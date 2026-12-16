package com.klu.ecommerce.pattern.builder;

import java.math.BigDecimal;

/**
 * Tasarım Deseni #6: BUILDER
 * Çok sayıda opsiyonel arama/filtreleme kriteri içeren ürün sorgu nesnesini
 * okunabilir, güvenli ve değişmez (immutable) biçimde inşa eder.
 */
public final class ProductFilterCriteria {

    private final String keyword;
    private final Long categoryId;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final boolean onlyActive;

    private ProductFilterCriteria(Builder builder) {
        this.keyword = builder.keyword;
        this.categoryId = builder.categoryId;
        this.minPrice = builder.minPrice;
        this.maxPrice = builder.maxPrice;
        this.onlyActive = builder.onlyActive;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getKeyword() {
        return keyword;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public boolean isOnlyActive() {
        return onlyActive;
    }

    public static final class Builder {
        private String keyword;
        private Long categoryId;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private boolean onlyActive = true;

        public Builder keyword(String keyword) {
            this.keyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
            return this;
        }

        public Builder categoryId(Long categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public Builder minPrice(BigDecimal minPrice) {
            this.minPrice = minPrice;
            return this;
        }

        public Builder maxPrice(BigDecimal maxPrice) {
            this.maxPrice = maxPrice;
            return this;
        }

        public Builder onlyActive(boolean onlyActive) {
            this.onlyActive = onlyActive;
            return this;
        }

        public ProductFilterCriteria build() {
            if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
                throw new IllegalArgumentException("Minimum fiyat maksimum fiyattan büyük olamaz.");
            }
            return new ProductFilterCriteria(this);
        }
    }
}
