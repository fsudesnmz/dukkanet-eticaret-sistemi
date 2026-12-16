package com.klu.ecommerce.pattern.observer;

/**
 * Tasarım Deseni #3: OBSERVER
 * Sipariş olaylarını dinleyen gözlemci sözleşmesi.
 */
public interface OrderObserver {
    void onOrderEvent(OrderEvent event);
}
