package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

public class CreatedState implements OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CREATED;
    }

    @Override
    public List<OrderStatus> allowedNextStatuses() {
        return List.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED);
    }

    @Override
    public boolean canCustomerCancel() {
        return true;
    }

    @Override
    public String getCustomerHint() {
        return "Siparişiniz alındı ve yönetici onayı bekliyor. İsterseniz iptal edebilirsiniz.";
    }
}
