package com.riseup.notification.provider;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.enums.NotificationChannel;

public interface NotificationChannelProvider {
    NotificationChannel getChannel();
    String getProviderName();
    boolean send(Notification notification);
}
