package com.klu.ecommerce.pattern.strategy;

import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Order(1)
public class VipLoyaltyDiscountStrategy implements PricingStrategy {

    @Override
    public boolean isApplicable(CustomerUser customer, BigDecimal subtotal) {
        return customer != null && customer.isVipCustomer()
                && subtotal != null && subtotal.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public PricingBreakdown calculate(CustomerUser customer, BigDecimal subtotal) {
        SystemRuleManager rules = SystemRuleManager.getInstance();
        BigDecimal safeSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = safeSubtotal.multiply(rules.getVipDiscountRate())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountedSubtotal = safeSubtotal.subtract(discount);
        BigDecimal shippingFee = discountedSubtotal.compareTo(rules.getFreeShippingThreshold()) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : rules.getStandardShippingFee();
        BigDecimal total = discountedSubtotal.add(shippingFee).setScale(2, RoundingMode.HALF_UP);
        return new PricingBreakdown(safeSubtotal, discount, shippingFee, total, getStrategyName());
    }

    @Override
    public String getStrategyName() {
        return "VIP Sadakat İndirimi (%10)";
    }
}
