package com.dharan.notificationlab.repository;

import com.dharan.notificationlab.util.LabLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationLog {

    private final List<String> entries = new ArrayList<>();

    public NotificationLog() {
        LabLog.lifecycle("NotificationLog", "constructor");
    }

    @PostConstruct
    void opened() {
        LabLog.lifecycle("NotificationLog", "@PostConstruct");
    }

    @PreDestroy
    void closed() {
        LabLog.lifecycle("NotificationLog", "@PreDestroy, " + entries.size() + " entries kept");
    }

    public void record(String channel, String recipient, String message) {
        entries.add(channel + " -> " + recipient + ": " + message);
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
