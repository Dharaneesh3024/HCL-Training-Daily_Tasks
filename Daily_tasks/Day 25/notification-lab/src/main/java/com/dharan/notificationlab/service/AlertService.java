package com.dharan.notificationlab.service;

import com.dharan.notificationlab.notification.NotificationSender;
import com.dharan.notificationlab.repository.NotificationLog;
import com.dharan.notificationlab.util.LabLog;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

    private final NotificationSender sender;
    private final NotificationLog log;

    public AlertService(@Qualifier("smsSender") NotificationSender sender, NotificationLog log) {
        this.sender = sender;
        this.log = log;
        LabLog.lifecycle("AlertService", "constructor, sender is " + sender.channel());
    }

    public void raise(String recipient, String text) {
        sender.send(recipient, "ALERT: " + text);
    }

    public String senderChannel() {
        return sender.channel();
    }

    public NotificationLog log() {
        return log;
    }
}
