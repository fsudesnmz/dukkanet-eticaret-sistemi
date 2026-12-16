package com.klu.ecommerce.pattern.factory;

import com.klu.ecommerce.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.util.UUID;

public class CashOnDeliveryPaymentProcessor implements PaymentProcessor {

    private static final BigDecimal MAX_COD_LIMIT = new BigDecimal("15000.00");

    @Override
    public PaymentResult process(String orderNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Ödeme tutarı sıfırdan büyük olmalıdır.");
        }
        if (amount.compareTo(MAX_COD_LIMIT) > 0) {
            throw new BusinessRuleException(
                    "Kapıda ödeme yöntemi 15.000 TL üzerindeki siparişlerde kullanılamaz.");
        }
        String ref = "COD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(true, ref, "Kapıda ödeme kaydı oluşturuldu (" + ref + ")");
    }

    @Override
    public String getChannelName() {
        return "Kapıda Ödeme";
    }
}
