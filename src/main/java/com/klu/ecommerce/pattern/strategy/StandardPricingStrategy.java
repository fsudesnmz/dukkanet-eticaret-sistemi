package com.klu.ecommerce.pattern.strategy;

import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Order(3)
public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public boolean isApplicable(CustomerUser customer, BigDecimal subtotal) {
        return true;
    }

    @Override
    public PricingBreakdown calculate(CustomerUser customer, BigDecimal subtotal) {
        BigDecimal safeSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal shippingFee = SystemRuleManager.getInstance().getStandardShippingFee();
        BigDecimal total = safeSubtotal.add(shippingFee).setScale(2, RoundingMode.HALF_UP);
        return new PricingBreakdown(safeSubtotal, BigDecimal.ZERO.setScale(2), shippingFee, total, getStrategyName());
    }

    @Override
    public String getStrategyName() {
        return "Standart Kargo Fiyatlandırması";
    }
}
