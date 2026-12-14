package com.dharan.notificationlab.notification;

import com.dharan.notificationlab.repository.NotificationLog;
import com.dharan.notificationlab.util.LabLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class SmsSender implements NotificationSender {

    private final NotificationLog log;
    private final DeliveryPolicy policy;

    public SmsSender(NotificationLog log, DeliveryPolicy policy) {
        this.log = log;
        this.policy = policy;
        LabLog.lifecycle("SmsSender", "constructor");
    }

    @PostConstruct
    void connect() {
        LabLog.lifecycle("SmsSender", "@PostConstruct");
    }

    @PreDestroy
    void disconnect() {
        LabLog.lifecycle("SmsSender", "@PreDestroy");
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public void send(String recipient, String message) {
        log.record(channel(), recipient, message);
        LabLog.line("  SMS   to " + recipient + " | " + message + " | retries allowed: " + policy.maxRetries());
    }
}
