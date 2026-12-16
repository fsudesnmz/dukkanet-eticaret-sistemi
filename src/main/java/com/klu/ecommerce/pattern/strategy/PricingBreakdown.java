package com.klu.ecommerce.pattern.strategy;

import java.math.BigDecimal;

public record PricingBreakdown(
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        String strategyName
) {
}
