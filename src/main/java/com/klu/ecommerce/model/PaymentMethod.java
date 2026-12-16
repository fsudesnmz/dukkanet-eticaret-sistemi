package com.klu.ecommerce.model;

public enum PaymentMethod {
    CREDIT_CARD("Kredi / Banka Kartı"),
    BANK_TRANSFER("Havale / EFT"),
    CASH_ON_DELIVERY("Kapıda Ödeme");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
