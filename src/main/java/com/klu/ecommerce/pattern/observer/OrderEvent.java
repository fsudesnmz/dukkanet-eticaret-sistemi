package com.klu.ecommerce.pattern.observer;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

public record OrderEvent(
        Order order,
        OrderEventType eventType,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        String actorUsername,
        String detailMessage
) {
}
