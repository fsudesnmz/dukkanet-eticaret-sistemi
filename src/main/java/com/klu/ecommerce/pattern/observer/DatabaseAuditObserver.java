package com.klu.ecommerce.pattern.observer;

import com.klu.ecommerce.model.OrderEventLog;
import com.klu.ecommerce.repository.OrderEventLogRepository;
import org.springframework.stereotype.Component;

/**
 * Somut Gözlemci #1: Sipariş oluşturma ve durum değişikliği olaylarını
 * kalıcı olarak MySQL order_event_logs tablosuna kaydeder.
 */
@Component
public class DatabaseAuditObserver extends AbstractOrderObserver {

    private final OrderEventLogRepository orderEventLogRepository;

    public DatabaseAuditObserver(OrderEventLogRepository orderEventLogRepository) {
        this.orderEventLogRepository = orderEventLogRepository;
    }

    @Override
    protected void handleEvent(OrderEvent event, String formattedMessage) {
        OrderEventLog log = new OrderEventLog();
        log.setOrder(event.order());
        log.setEventType(event.eventType().name());
        log.setActorUsername(event.actorUsername());
        log.setMessage(formattedMessage);
        orderEventLogRepository.save(log);
    }
}
