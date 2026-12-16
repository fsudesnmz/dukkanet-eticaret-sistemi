package com.klu.ecommerce.pattern.strategy;

import com.klu.ecommerce.model.CustomerUser;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Müşteri ve sepet tutarına en uygun fiyatlandırma stratejisini seçer.
 */
@Component
public class PricingStrategySelector {

    private final List<PricingStrategy> strategies;

    public PricingStrategySelector(List<PricingStrategy> strategies) {
        this.strategies = strategies;
    }

    public PricingBreakdown evaluate(CustomerUser customer, BigDecimal subtotal) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            BigDecimal zero = BigDecimal.ZERO.setScale(2);
            return new PricingBreakdown(zero, zero, zero, zero, "Boş Sepet");
        }
        return strategies.stream()
                .filter(strategy -> strategy.isApplicable(customer, subtotal))
                .findFirst()
                .map(strategy -> strategy.calculate(customer, subtotal))
                .orElseThrow(() -> new IllegalStateException("Uygun fiyatlandırma stratejisi bulunamadı."));
    }
}
