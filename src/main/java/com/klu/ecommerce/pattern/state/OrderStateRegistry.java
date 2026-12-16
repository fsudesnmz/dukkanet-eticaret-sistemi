package com.klu.ecommerce.pattern.state;

import com.klu.ecommerce.model.OrderStatus;

import java.util.EnumMap;
import java.util.Map;

/**
 * EnumMap üzerinden her OrderStatus için karşılık gelen OrderState nesnesini sağlar.
 */
public final class OrderStateRegistry {

    private static final Map<OrderStatus, OrderState> STATES = new EnumMap<>(OrderStatus.class);

    static {
        STATES.put(OrderStatus.CREATED, new CreatedState());
        STATES.put(OrderStatus.CONFIRMED, new ConfirmedState());
        STATES.put(OrderStatus.PREPARING, new PreparingState());
        STATES.put(OrderStatus.SHIPPED, new ShippedState());
        STATES.put(OrderStatus.DELIVERED, new DeliveredState());
        STATES.put(OrderStatus.CANCELLED, new CancelledState());
    }

    private OrderStateRegistry() {
    }

    public static OrderState getState(OrderStatus status) {
        OrderState state = STATES.get(status);
        if (state == null) {
            throw new IllegalArgumentException("Tanımsız sipariş durumu: " + status);
        }
        return state;
    }
}
