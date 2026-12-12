package com.dharan.aivalidation.check;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Describe {

    private Describe() {
    }

    public static String money(Map<String, BigDecimal> map) {
        return map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue().stripTrailingZeros().toPlainString())
                .collect(Collectors.joining(", "));
    }

    public static String names(List<String> names) {
        return String.join(", ", names);
    }

    public static String decimals(Map<String, Double> map) {
        return map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", "));
    }
}
