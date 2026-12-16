package com.klu.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class SystemRuleUpdateRequest {

    @NotNull
    @DecimalMin(value = "0.00", message = "Ücretsiz kargo eşiği 0'dan küçük olamaz.")
    private BigDecimal freeShippingThreshold;

    @NotNull
    @DecimalMin(value = "0.00", message = "Standart kargo ücreti 0'dan küçük olamaz.")
    private BigDecimal standardShippingFee;

    @NotNull
    @DecimalMin(value = "0.00", message = "VIP indirim oranı 0'dan küçük olamaz.")
    private BigDecimal vipDiscountRate;

    @Min(value = 0, message = "Düşük stok eşiği 0'dan küçük olamaz.")
    private int lowStockThreshold;

    @Min(value = 1, message = "Maksimum kalem adedi en az 1 olmalıdır.")
    private int maxQuantityPerItem;

    public BigDecimal getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) {
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public BigDecimal getStandardShippingFee() {
        return standardShippingFee;
    }

    public void setStandardShippingFee(BigDecimal standardShippingFee) {
        this.standardShippingFee = standardShippingFee;
    }

    public BigDecimal getVipDiscountRate() {
        return vipDiscountRate;
    }

    public void setVipDiscountRate(BigDecimal vipDiscountRate) {
        this.vipDiscountRate = vipDiscountRate;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getMaxQuantityPerItem() {
        return maxQuantityPerItem;
    }

    public void setMaxQuantityPerItem(int maxQuantityPerItem) {
        this.maxQuantityPerItem = maxQuantityPerItem;
    }
}
