package com.klu.ecommerce.pattern.observer;

import com.klu.ecommerce.model.UserNotification;
import com.klu.ecommerce.repository.UserNotificationRepository;
import org.springframework.stereotype.Component;

/**
 * Somut Gözlemci #2: Sipariş olaylarında ilgili müşteriye uygulama içi
 * kalıcı bildirim üretir (user_notifications tablosu).
 */
@Component
public class CustomerNotificationObserver extends AbstractOrderObserver {

    private final UserNotificationRepository notificationRepository;

    public CustomerNotificationObserver(UserNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    protected void handleEvent(OrderEvent event, String formattedMessage) {
        UserNotification notification = new UserNotification();
        notification.setUser(event.order().getCustomer());
        notification.setOrderId(event.order().getId());
        notification.setTitle(switch (event.eventType()) {
            case ORDER_CREATED -> "Siparişiniz Alındı: " + event.order().getOrderNumber();
            case STATUS_CHANGED -> "Sipariş Durumu Güncellendi: " + event.newStatus().getDisplayName();
            case ORDER_CANCELLED -> "Sipariş İptal Edildi: " + event.order().getOrderNumber();
        });
        notification.setMessage(formattedMessage);
        notification.setRead(false);
        notificationRepository.save(notification);
    }
}
