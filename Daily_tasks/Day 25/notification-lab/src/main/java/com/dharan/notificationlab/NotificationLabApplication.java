package com.dharan.notificationlab;

import com.dharan.notificationlab.config.AppConfig;
import com.dharan.notificationlab.demo.InjectionDemo;
import com.dharan.notificationlab.demo.ScopeDemo;
import com.dharan.notificationlab.util.LabLog;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class NotificationLabApplication {

    public static void main(String[] args) {
        LabLog.heading("Starting the container");
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            LabLog.line("  container ready, " + context.getBeanDefinitionCount() + " bean definitions");
            InjectionDemo.run(context);
            ScopeDemo.run(context);
        }
    }
}
