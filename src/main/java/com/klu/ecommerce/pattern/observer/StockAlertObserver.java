package com.klu.ecommerce.pattern.observer;

import com.klu.ecommerce.model.OrderEventLog;
import com.klu.ecommerce.model.OrderItem;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.repository.OrderEventLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Somut Gözlemci #3: Sipariş oluşturulduğunda ürünleri kontrol eder;
 * Singleton SystemRuleManager üzerindeki düşük stok eşiğinin altına düşen
 * ürünler için yönetici uyarı logu üretir.
 */
@Component
public class StockAlertObserver extends AbstractOrderObserver {

    private static final Logger log = LoggerFactory.getLogger(StockAlertObserver.class);

    private final OrderEventLogRepository orderEventLogRepository;

    public StockAlertObserver(OrderEventLogRepository orderEventLogRepository) {
        this.orderEventLogRepository = orderEventLogRepository;
    }

    @Override
    protected boolean supports(OrderEvent event) {
        return event.eventType() == OrderEventType.ORDER_CREATED;
    }

    @Override
    protected void handleEvent(OrderEvent event, String formattedMessage) {
        int threshold = SystemRuleManager.getInstance().getLowStockThreshold();
        for (OrderItem item : event.order().getItems()) {
            int remaining = item.getProduct().getStockQuantity();
            if (remaining <= threshold) {
                String alertMsg = String.format(
                        "DÜŞÜK STOK UYARISI: '%s' (SKU: %s) kalan stok: %d (Eşik: %d)",
                        item.getProduct().getName(),
                        item.getProduct().getSku(),
                        remaining,
                        threshold);
                log.warn(alertMsg);

                OrderEventLog alertLog = new OrderEventLog();
                alertLog.setOrder(event.order());
                alertLog.setEventType("LOW_STOCK_ALERT");
                alertLog.setActorUsername("SYSTEM");
                alertLog.setMessage(alertMsg);
                orderEventLogRepository.save(alertLog);
            }
        }
    }
}
