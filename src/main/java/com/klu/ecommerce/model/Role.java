package com.klu.ecommerce.model;

public enum Role {
    CUSTOMER("Müşteri"),
    ADMIN("Yönetici");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
