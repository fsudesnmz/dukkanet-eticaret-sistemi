package com.klu.ecommerce.pattern.strategy;

import com.klu.ecommerce.model.CustomerUser;

import java.math.BigDecimal;

/**
 * Tasarım Deseni #5: STRATEGY
 * Sepet ara toplamına göre indirim, kargo ücreti ve nihai sipariş tutarı
 * hesaplama algoritmalarını birbirinden ayırarak değiştirilebilir kılar.
 */
public interface PricingStrategy {
    boolean isApplicable(CustomerUser customer, BigDecimal subtotal);
    PricingBreakdown calculate(CustomerUser customer, BigDecimal subtotal);
    String getStrategyName();
}
