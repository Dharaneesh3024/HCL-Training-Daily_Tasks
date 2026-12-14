package com.dharan.notificationlab.service;

import com.dharan.notificationlab.notification.NotificationSender;
import com.dharan.notificationlab.repository.NotificationLog;
import com.dharan.notificationlab.template.MessageTemplate;
import com.dharan.notificationlab.util.LabLog;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender sender;
    private final NotificationLog log;
    private final ObjectProvider<MessageTemplate> templates;

    public NotificationService(NotificationSender sender, NotificationLog log,
                               ObjectProvider<MessageTemplate> templates) {
        this.sender = sender;
        this.log = log;
        this.templates = templates;
        LabLog.lifecycle("NotificationService", "constructor, sender is " + sender.channel());
    }

    public void welcome(String recipient, String name) {
        MessageTemplate template = templates.getObject();
        LabLog.line("  using MessageTemplate #" + template.number() + " (" + LabLog.hash(template) + ")");
        sender.send(recipient, template.welcome(name));
    }

    public String senderChannel() {
        return sender.channel();
    }

    public NotificationLog log() {
        return log;
    }
}
