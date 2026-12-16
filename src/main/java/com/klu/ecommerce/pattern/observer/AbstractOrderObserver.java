package com.klu.ecommerce.pattern.observer;

/**
 * Soyut Sınıf #3 (Abstract Class):
 * Gözlemciler için ortak şablon akışını (olay filtreleme + biçimlendirme + işleme) tanımlar.
 */
public abstract class AbstractOrderObserver implements OrderObserver {

    @Override
    public final void onOrderEvent(OrderEvent event) {
        if (event == null || !supports(event)) {
            return;
        }
        String formattedMessage = formatMessage(event);
        handleEvent(event, formattedMessage);
    }

    protected boolean supports(OrderEvent event) {
        return true;
    }

    protected String formatMessage(OrderEvent event) {
        if (event.detailMessage() != null && !event.detailMessage().isBlank()) {
            return event.detailMessage();
        }
        return switch (event.eventType()) {
            case ORDER_CREATED -> String.format("Sipariş %s oluşturuldu (Durum: %s).",
                    event.order().getOrderNumber(), event.newStatus().getDisplayName());
            case STATUS_CHANGED -> String.format("Sipariş %s durumu güncellendi: %s -> %s.",
                    event.order().getOrderNumber(),
                    event.previousStatus() != null ? event.previousStatus().getDisplayName() : "-",
                    event.newStatus().getDisplayName());
            case ORDER_CANCELLED -> String.format("Sipariş %s iptal edildi (%s).",
                    event.order().getOrderNumber(), event.actorUsername());
        };
    }

    protected abstract void handleEvent(OrderEvent event, String formattedMessage);
}
