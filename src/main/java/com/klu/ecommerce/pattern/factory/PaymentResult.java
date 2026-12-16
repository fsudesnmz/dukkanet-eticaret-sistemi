package com.klu.ecommerce.pattern.factory;

import java.math.BigDecimal;

public record PaymentResult(boolean success, String referenceCode, String message) {
}
