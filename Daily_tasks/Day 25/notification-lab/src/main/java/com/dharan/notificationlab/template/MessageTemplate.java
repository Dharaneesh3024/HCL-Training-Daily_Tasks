package com.dharan.notificationlab.template;

import com.dharan.notificationlab.util.LabLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class MessageTemplate {

    private static final AtomicInteger CREATED = new AtomicInteger();

    private final int number = CREATED.incrementAndGet();

    public MessageTemplate() {
        LabLog.lifecycle("MessageTemplate", "constructor, instance #" + number);
    }

    @PostConstruct
    void ready() {
        LabLog.lifecycle("MessageTemplate", "@PostConstruct, instance #" + number);
    }

    @PreDestroy
    void discarded() {
        LabLog.lifecycle("MessageTemplate", "@PreDestroy, instance #" + number);
    }

    public int number() {
        return number;
    }

    public String welcome(String name) {
        return "Welcome " + name + ", your account is ready";
    }
}
