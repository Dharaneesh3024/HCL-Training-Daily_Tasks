package com.dharan.notificationlab.demo;

import com.dharan.notificationlab.repository.NotificationLog;
import com.dharan.notificationlab.service.AlertService;
import com.dharan.notificationlab.service.NotificationService;
import com.dharan.notificationlab.template.MessageTemplate;
import com.dharan.notificationlab.util.LabLog;
import org.springframework.context.support.AbstractApplicationContext;

public final class ScopeDemo {

    private ScopeDemo() {
    }

    public static void run(AbstractApplicationContext context) {
        LabLog.heading("Singleton scope: NotificationLog");
        NotificationLog first = context.getBean(NotificationLog.class);
        NotificationLog second = context.getBean(NotificationLog.class);
        NotificationLog inService = context.getBean(NotificationService.class).log();
        NotificationLog inAlerts = context.getBean(AlertService.class).log();
        LabLog.line("  getBean #1            " + LabLog.hash(first));
        LabLog.line("  getBean #2            " + LabLog.hash(second));
        LabLog.line("  inside service        " + LabLog.hash(inService));
        LabLog.line("  inside alert service  " + LabLog.hash(inAlerts));
        LabLog.line("  same instance everywhere: " + (first == second && second == inService && inService == inAlerts));

        LabLog.heading("Prototype scope: MessageTemplate");
        MessageTemplate one = context.getBean(MessageTemplate.class);
        MessageTemplate two = context.getBean(MessageTemplate.class);
        LabLog.line("  getBean #1  instance #" + one.number() + "  " + LabLog.hash(one));
        LabLog.line("  getBean #2  instance #" + two.number() + "  " + LabLog.hash(two));
        LabLog.line("  same instance: " + (one == two));

        LabLog.heading("Messages recorded by the singleton log");
        first.entries().forEach(entry -> LabLog.line("  " + entry));
        LabLog.heading("Closing the context");
    }
}
