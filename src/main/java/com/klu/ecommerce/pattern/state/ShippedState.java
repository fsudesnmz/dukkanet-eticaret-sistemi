package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

public class ShippedState implements OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.SHIPPED;
    }

    @Override
    public List<OrderStatus> allowedNextStatuses() {
        return List.of(OrderStatus.DELIVERED);
    }

    @Override
    public boolean canCustomerCancel() {
        return false;
    }

    @Override
    public String getCustomerHint() {
        return "Siparişiniz kargoya verildi. Kargodaki siparişler iptal edilemez.";
    }
}
