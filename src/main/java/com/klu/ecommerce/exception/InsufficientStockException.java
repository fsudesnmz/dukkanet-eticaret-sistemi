package com.klu.ecommerce.exception;

public class InsufficientStockException extends BusinessRuleException {
    public InsufficientStockException(String productName, int requested, int available) {
        super(String.format("'%s' ürünü için yetersiz stok! İstenen: %d, Mevcut stok: %d",
                productName, requested, available));
    }
}
