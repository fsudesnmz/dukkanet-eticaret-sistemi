package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.model.OrderStatus;

import java.util.List;

public class PreparingState implements OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PREPARING;
    }

    @Override
    public List<OrderStatus> allowedNextStatuses() {
        return List.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED);
    }

    @Override
    public boolean canCustomerCancel() {
        return true;
    }

    @Override
    public String getCustomerHint() {
        return "Siparişiniz paketleniyor. Kargoya verilmeden önce iptal talebi oluşturabilirsiniz.";
    }
}
