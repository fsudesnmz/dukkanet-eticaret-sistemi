package com.klu.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductForm {

    private Long id;

    @NotBlank(message = "Ürün adı zorunludur.")
    @Size(min = 2, max = 150, message = "Ürün adı 2 ile 150 karakter arasında olmalıdır.")
    private String name;

    @NotBlank(message = "Stok kodu (SKU) zorunludur.")
    @Size(min = 2, max = 50, message = "SKU 2 ile 50 karakter arasında olmalıdır.")
    private String sku;

    private String description;

    @NotNull(message = "Fiyat zorunludur.")
    @DecimalMin(value = "0.01", message = "Fiyat 0'dan büyük olmalıdır.")
    private BigDecimal price;

    @NotNull(message = "Stok miktarı zorunludur.")
    @Min(value = 0, message = "Stok miktarı 0'dan küçük olamaz.")
    private Integer stockQuantity = 0;

    @NotNull(message = "Kategori seçimi zorunludur.")
    private Long categoryId;

    @Size(max = 500, message = "Görsel URL en fazla 500 karakter olabilir.")
    private String imageUrl;

    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
