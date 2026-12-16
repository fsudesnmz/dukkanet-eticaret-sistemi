package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.exception.InvalidOrderStateException;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

/**
 * Tasarım Deseni #4: STATE
 * Siparişin bulunduğu duruma göre geçerli durum geçişlerini, müşteri iptal
 * yetkisini ve durum açıklamasını kapsüller.
 */
public interface OrderState {

    OrderStatus getStatus();

    List<OrderStatus> allowedNextStatuses();

    boolean canCustomerCancel();

    String getCustomerHint();

    default void transitionTo(Order order, OrderStatus targetStatus) {
        if (targetStatus == null) {
            throw new InvalidOrderStateException("Hedef sipariş durumu boş olamaz.");
        }
        if (targetStatus == getStatus()) {
            throw new InvalidOrderStateException(
                    "Sipariş zaten '" + getStatus().getDisplayName() + "' durumundadır.");
        }
        if (!allowedNextStatuses().contains(targetStatus)) {
            throw new InvalidOrderStateException(String.format(
                    "Geçersiz durum geçişi: '%s' durumundaki sipariş '%s' durumuna geçirilemez.",
                    getStatus().getDisplayName(), targetStatus.getDisplayName()));
        }
        order.setStatus(targetStatus);
    }
}
