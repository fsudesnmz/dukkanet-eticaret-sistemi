package com.klu.ecommerce.pattern.factory;

import com.klu.ecommerce.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tasarım Deseni #2: FACTORY METHOD
 * Ödeme yöntemine göre uygun PaymentProcessor nesnesinin oluşturulmasını kapsüller.
 * İstemci sınıflar (OrderService) somut ödeme işlemci sınıflarını bilmez.
 */
@Component
public class PaymentProcessorFactory {

    private final Map<PaymentMethod, Supplier<PaymentProcessor>> registry = new EnumMap<>(PaymentMethod.class);

    public PaymentProcessorFactory() {
        registry.put(PaymentMethod.CREDIT_CARD, CreditCardPaymentProcessor::new);
        registry.put(PaymentMethod.BANK_TRANSFER, BankTransferPaymentProcessor::new);
        registry.put(PaymentMethod.CASH_ON_DELIVERY, CashOnDeliveryPaymentProcessor::new);
    }

    public PaymentProcessor createProcessor(PaymentMethod method) {
        if (method == null || !registry.containsKey(method)) {
            throw new IllegalArgumentException("Desteklenmeyen ödeme yöntemi: " + method);
        }
        return registry.get(method).get();
    }
}
