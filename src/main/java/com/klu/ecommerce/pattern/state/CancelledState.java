package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.exception.InvalidOrderStateException;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

public class CancelledState implements OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }

    @Override
    public List<OrderStatus> allowedNextStatuses() {
        return List.of();
    }

    @Override
    public boolean canCustomerCancel() {
        return false;
    }

    @Override
    public String getCustomerHint() {
        return "Sipariş iptal edilmiştir. Son durumdur, tekrar aktif edilemez.";
    }

    @Override
    public void transitionTo(Order order, OrderStatus targetStatus) {
        throw new InvalidOrderStateException(
                "İptal edilmiş bir sipariş başka bir duruma geçirilemez.");
    }
}
