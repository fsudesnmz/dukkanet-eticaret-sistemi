package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.exception.InvalidOrderStateException;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

public class DeliveredState implements OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DELIVERED;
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
        return "Siparişiniz teslim edildi. Son durumdur, değişiklik yapılamaz.";
    }

    @Override
    public void transitionTo(Order order, OrderStatus targetStatus) {
        throw new InvalidOrderStateException(
                "Teslim edilmiş bir siparişin durumu değiştirilemez veya iptal edilemez.");
    }
}
