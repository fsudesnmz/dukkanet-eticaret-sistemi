package com.klu.ecommerce.pattern.strategy;

import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Order(2)
public class FreeShippingOverThresholdStrategy implements PricingStrategy {

    @Override
    public boolean isApplicable(CustomerUser customer, BigDecimal subtotal) {
        BigDecimal threshold = SystemRuleManager.getInstance().getFreeShippingThreshold();
        return subtotal != null && subtotal.compareTo(threshold) >= 0;
    }

    @Override
    public PricingBreakdown calculate(CustomerUser customer, BigDecimal subtotal) {
        BigDecimal safeSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal zero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return new PricingBreakdown(safeSubtotal, zero, zero, safeSubtotal, getStrategyName());
    }

    @Override
    public String getStrategyName() {
        return "Eşik Üstü Ücretsiz Kargo";
    }
}
