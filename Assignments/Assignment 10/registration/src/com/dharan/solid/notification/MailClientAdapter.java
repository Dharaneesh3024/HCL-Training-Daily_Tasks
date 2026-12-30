package com.dharan.solid.notification;

import java.util.Map;

public class MailClientAdapter implements EmailSender {

    private final ThirdPartyMailClient client;

    public MailClientAdapter(ThirdPartyMailClient client) {
        this.client = client;
    }

    @Override
    public void send(String to, String subject, String body) {
        client.dispatch(Map.of("recipient", to, "title", subject, "text", body));
    }
}
