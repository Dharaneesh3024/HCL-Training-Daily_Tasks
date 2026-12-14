package com.dharan.notificationlab.util;

public final class LabLog {

    private LabLog() {
    }

    public static void lifecycle(String bean, String phase) {
        System.out.printf("[lifecycle] %-16s %s%n", bean, phase);
    }

    public static void line(String text) {
        System.out.println(text);
    }

    public static void heading(String title) {
        System.out.println();
        System.out.println("== " + title + " ==");
    }

    public static String hash(Object bean) {
        return Integer.toHexString(System.identityHashCode(bean));
    }
}
