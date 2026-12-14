package com.dharan.notificationlab.config;

import com.dharan.notificationlab.notification.DeliveryPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.dharan.notificationlab")
public class AppConfig {

    @Bean(initMethod = "start", destroyMethod = "stop")
    public DeliveryPolicy deliveryPolicy() {
        return new DeliveryPolicy(3);
    }
}
