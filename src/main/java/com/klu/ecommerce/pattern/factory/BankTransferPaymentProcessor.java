package com.klu.ecommerce.pattern.factory;

import com.klu.ecommerce.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.util.UUID;

public class BankTransferPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(String orderNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Havale/EFT tutarı sıfırdan büyük olmalıdır.");
        }
        String ref = "EFT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(true, ref, "Havale/EFT ödeme talimatı oluşturuldu (" + ref + ")");
    }

    @Override
    public String getChannelName() {
        return "Havale / EFT";
    }
}
