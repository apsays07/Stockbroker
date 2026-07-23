package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.enums.NotificationChannel;

public interface NotificationProvider {
    NotificationChannel getChannel();
    String getProviderName();
    NotificationDelivery send(Notification notification);
}
