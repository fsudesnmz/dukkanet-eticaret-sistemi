package com.klu.ecommerce.model;

public enum OrderStatus {
    CREATED("Oluşturuldu", "secondary", 1),
    CONFIRMED("Onaylandı", "info", 2),
    PREPARING("Hazırlanıyor", "warning", 3),
    SHIPPED("Kargoya Verildi", "primary", 4),
    DELIVERED("Teslim Edildi", "success", 5),
    CANCELLED("İptal Edildi", "danger", 0);

    private final String displayName;
    private final String badgeClass;
    private final int stepOrder;

    OrderStatus(String displayName, String badgeClass, int stepOrder) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.stepOrder = stepOrder;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public int getStepOrder() {
        return stepOrder;
    }
}
