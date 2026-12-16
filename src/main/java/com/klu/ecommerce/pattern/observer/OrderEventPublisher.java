package com.klu.ecommerce.pattern.observer;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tasarım Deseni #3: OBSERVER (Subject / Publisher)
 * Sipariş olayları gerçekleştiğinde kayıtlı tüm gözlemcilere bildirim gönderir.
 */
@Component
public class OrderEventPublisher {

    private final List<OrderObserver> observers = new CopyOnWriteArrayList<>();

    public OrderEventPublisher(List<OrderObserver> initialObservers) {
        if (initialObservers != null) {
            this.observers.addAll(initialObservers);
        }
    }

    public void registerObserver(OrderObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    public void publish(OrderEvent event) {
        for (OrderObserver observer : observers) {
            observer.onOrderEvent(event);
        }
    }

    public int getObserverCount() {
        return observers.size();
    }
}
