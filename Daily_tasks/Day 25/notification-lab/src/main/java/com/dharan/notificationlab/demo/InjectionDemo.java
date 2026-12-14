package com.dharan.notificationlab.demo;

import com.dharan.notificationlab.notification.NotificationSender;
import com.dharan.notificationlab.service.AlertService;
import com.dharan.notificationlab.service.NotificationService;
import com.dharan.notificationlab.util.LabLog;
import java.util.Map;
import org.springframework.context.annotation.Primary;
import org.springframework.context.support.AbstractApplicationContext;

public final class InjectionDemo {

    private InjectionDemo() {
    }

    public static void run(AbstractApplicationContext context) {
        LabLog.heading("NotificationSender beans in the container");
        Map<String, NotificationSender> senders = context.getBeansOfType(NotificationSender.class);
        senders.forEach((name, bean) -> {
            boolean primary = context.findAnnotationOnBean(name, Primary.class) != null;
            LabLog.line("  " + name + " -> " + bean.getClass().getSimpleName() + (primary ? "  [@Primary]" : ""));
        });

        LabLog.heading("Constructor injection with @Primary");
        NotificationService notifications = context.getBean(NotificationService.class);
        LabLog.line("  NotificationService received the " + notifications.senderChannel() + " sender");
        notifications.welcome("arun@college.edu", "Arun");

        LabLog.heading("Constructor injection with @Qualifier");
        AlertService alerts = context.getBean(AlertService.class);
        LabLog.line("  AlertService received the " + alerts.senderChannel() + " sender");
        alerts.raise("9827058325", "payment pending for booking 4");
    }
}
