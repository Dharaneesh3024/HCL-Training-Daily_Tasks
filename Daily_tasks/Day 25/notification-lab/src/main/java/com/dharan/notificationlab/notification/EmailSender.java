package com.dharan.notificationlab.notification;

import com.dharan.notificationlab.repository.NotificationLog;
import com.dharan.notificationlab.util.LabLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class EmailSender implements NotificationSender {

    private final NotificationLog log;
    private final DeliveryPolicy policy;

    public EmailSender(NotificationLog log, DeliveryPolicy policy) {
        this.log = log;
        this.policy = policy;
        LabLog.lifecycle("EmailSender", "constructor");
    }

    @PostConstruct
    void connect() {
        LabLog.lifecycle("EmailSender", "@PostConstruct");
    }

    @PreDestroy
    void disconnect() {
        LabLog.lifecycle("EmailSender", "@PreDestroy");
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public void send(String recipient, String message) {
        log.record(channel(), recipient, message);
        LabLog.line("  EMAIL to " + recipient + " | " + message + " | retries allowed: " + policy.maxRetries());
    }
}
