package com.dharan.notificationlab.notification;

public interface NotificationSender {

    String channel();

    void send(String recipient, String message);
}
