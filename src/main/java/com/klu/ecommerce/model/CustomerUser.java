package com.klu.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "customers")
public class CustomerUser extends BaseUser {

    @Column(name = "default_address", length = 300)
    private String defaultAddress;

    @Column(length = 80)
    private String city;

    @Column(name = "loyalty_points", nullable = false)
    private int loyaltyPoints = 0;

    @Column(name = "total_spent", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalSpent = BigDecimal.ZERO;

    public CustomerUser() {
        setRole(Role.CUSTOMER);
    }

    @Override
    public String getDashboardPath() {
        return "/";
    }

    @Override
    public String getRoleDisplayName() {
        return "Müşteri";
    }

    @Override
    public boolean canManageCatalog() {
        return false;
    }

    @Override
    public boolean canPlaceOrder() {
        return isActive();
    }

    public boolean isVipCustomer() {
        return loyaltyPoints >= 500 || totalSpent.compareTo(new BigDecimal("10000.00")) >= 0;
    }

    public void registerOrderSpend(BigDecimal orderTotal) {
        if (orderTotal != null && orderTotal.compareTo(BigDecimal.ZERO) > 0) {
            this.totalSpent = this.totalSpent.add(orderTotal);
            this.loyaltyPoints += orderTotal.divideToIntegralValue(new BigDecimal("100")).intValue() * 5;
        }
    }

    public void revertOrderSpend(BigDecimal orderTotal) {
        if (orderTotal != null && orderTotal.compareTo(BigDecimal.ZERO) > 0) {
            this.totalSpent = this.totalSpent.subtract(orderTotal).max(BigDecimal.ZERO);
            int pointsToRevert = orderTotal.divideToIntegralValue(new BigDecimal("100")).intValue() * 5;
            this.loyaltyPoints = Math.max(0, this.loyaltyPoints - pointsToRevert);
        }
    }

    public String getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(String defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent;
    }
}
