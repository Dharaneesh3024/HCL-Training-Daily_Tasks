package com.dharan.solid.notification;

import java.util.Map;

public class ThirdPartyMailClient {

    public void dispatch(Map<String, String> envelope) {
        System.out.println("[mail] to=" + envelope.get("recipient") + " subject=" + envelope.get("title")
                + " text=" + envelope.get("text"));
    }
}
