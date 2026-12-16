package com.klu.ecommerce.pattern.factory;

import java.math.BigDecimal;

public interface PaymentProcessor {
    PaymentResult process(String orderNumber, BigDecimal amount);
    String getChannelName();
}
