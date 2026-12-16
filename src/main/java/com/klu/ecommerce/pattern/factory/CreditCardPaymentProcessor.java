package com.klu.ecommerce.pattern.factory;

import com.klu.ecommerce.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.util.UUID;

public class CreditCardPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(String orderNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Ödeme tutarı sıfırdan büyük olmalıdır.");
        }
        String ref = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(true, ref, "Kredi kartı provizyonu onaylandı (" + ref + ")");
    }

    @Override
    public String getChannelName() {
        return "Kredi / Banka Kartı";
    }
}
