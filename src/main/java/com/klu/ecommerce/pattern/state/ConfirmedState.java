package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

public class ConfirmedState implements OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CONFIRMED;
    }

    @Override
    public List<OrderStatus> allowedNextStatuses() {
        return List.of(OrderStatus.PREPARING, OrderStatus.CANCELLED);
    }

    @Override
    public boolean canCustomerCancel() {
        return true;
    }

    @Override
    public String getCustomerHint() {
        return "Siparişiniz onaylandı. Hazırlık aşamasına geçmeden önce iptal edebilirsiniz.";
    }
}
