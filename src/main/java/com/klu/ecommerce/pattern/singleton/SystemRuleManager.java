package com.klu.ecommerce.pattern.singleton;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Tasarım Deseni #1: SINGLETON
 * Uygulama genelindeki sistem iş kurallarını (ücretsiz kargo eşiği, standart kargo ücreti,
 * düşük stok uyarı sınırı, VIP indirim oranı, maksimum sipariş kalem adedi) ve tekil
 * sipariş numarası üretimini tek bir örnek üzerinden thread-safe biçimde yönetir.
 */
public final class SystemRuleManager {

    private static volatile SystemRuleManager instance;

    private BigDecimal freeShippingThreshold = new BigDecimal("1500.00");
    private BigDecimal standardShippingFee = new BigDecimal("59.90");
    private BigDecimal vipDiscountRate = new BigDecimal("0.10");
    private int lowStockThreshold = 5;
    private int maxQuantityPerItem = 20;

    private SystemRuleManager() {
    }

    public static SystemRuleManager getInstance() {
        if (instance == null) {
            synchronized (SystemRuleManager.class) {
                if (instance == null) {
                    instance = new SystemRuleManager();
                }
            }
        }
        return instance;
    }

    public synchronized void updateRules(BigDecimal freeShippingThreshold,
                                         BigDecimal standardShippingFee,
                                         BigDecimal vipDiscountRate,
                                         int lowStockThreshold,
                                         int maxQuantityPerItem) {
        if (freeShippingThreshold == null || freeShippingThreshold.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ücretsiz kargo eşiği negatif olamaz.");
        }
        if (standardShippingFee == null || standardShippingFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Standart kargo ücreti negatif olamaz.");
        }
        if (vipDiscountRate == null || vipDiscountRate.compareTo(BigDecimal.ZERO) < 0
                || vipDiscountRate.compareTo(new BigDecimal("0.50")) > 0) {
            throw new IllegalArgumentException("VIP indirim oranı %0 ile %50 arasında olmalıdır.");
        }
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("Düşük stok eşiği 0 veya büyük olmalıdır.");
        }
        if (maxQuantityPerItem < 1) {
            throw new IllegalArgumentException("Maksimum kalem adedi en az 1 olmalıdır.");
        }
        this.freeShippingThreshold = freeShippingThreshold;
        this.standardShippingFee = standardShippingFee;
        this.vipDiscountRate = vipDiscountRate;
        this.lowStockThreshold = lowStockThreshold;
        this.maxQuantityPerItem = maxQuantityPerItem;
    }

    public synchronized String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "KLU-" + datePart + "-" + randomPart;
    }

    public synchronized BigDecimal getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public synchronized BigDecimal getStandardShippingFee() {
        return standardShippingFee;
    }

    public synchronized BigDecimal getVipDiscountRate() {
        return vipDiscountRate;
    }

    public synchronized int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public synchronized int getMaxQuantityPerItem() {
        return maxQuantityPerItem;
    }
}
