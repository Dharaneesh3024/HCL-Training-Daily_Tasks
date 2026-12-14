package com.dharan.notificationlab.notification;

import com.dharan.notificationlab.util.LabLog;

public class DeliveryPolicy {

    private final int maxRetries;

    public DeliveryPolicy(int maxRetries) {
        this.maxRetries = maxRetries;
        LabLog.lifecycle("DeliveryPolicy", "constructor");
    }

    public int maxRetries() {
        return maxRetries;
    }

    public void start() {
        LabLog.lifecycle("DeliveryPolicy", "initMethod start()");
    }

    public void stop() {
        LabLog.lifecycle("DeliveryPolicy", "destroyMethod stop()");
    }
}
