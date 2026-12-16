package com.klu.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "system_settings")
public class SystemSetting extends BaseEntity {

    public static final String DEFAULT_KEY = "DEFAULT";

    @Column(name = "setting_key", nullable = false, unique = true, length = 40)
    private String settingKey = DEFAULT_KEY;

    @Column(name = "free_shipping_threshold", nullable = false, precision = 12, scale = 2)
    private BigDecimal freeShippingThreshold;

    @Column(name = "standard_shipping_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal standardShippingFee;

    @Column(name = "vip_discount_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal vipDiscountRate;

    @Column(name = "low_stock_threshold", nullable = false)
    private int lowStockThreshold;

    @Column(name = "max_quantity_per_item", nullable = false)
    private int maxQuantityPerItem;

    @Override
    public String getEntityLabel() {
        return "SistemAyarları:" + settingKey;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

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
