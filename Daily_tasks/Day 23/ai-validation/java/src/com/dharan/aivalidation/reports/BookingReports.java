package com.dharan.aivalidation.reports;

import com.dharan.aivalidation.model.Booking;
import com.dharan.aivalidation.model.BookingStatus;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class BookingReports {

    private static final Predicate<Booking> NOT_CANCELLED = b -> b.status() != BookingStatus.CANCELLED;

    private BookingReports() {
    }

    public static Map<String, BigDecimal> revenueByBranch(List<Booking> bookings) {
        return spendBy(bookings, Booking::branch).entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public static List<String> topCustomers(List<Booking> bookings, int limit) {
        return spendBy(bookings, Booking::customer).entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }

    public static Map<String, Double> averageDaysByCategory(List<Booking> bookings) {
        return bookings.stream()
                .filter(b -> b.status() == BookingStatus.COMPLETED)
                .collect(Collectors.groupingBy(Booking::category, TreeMap::new,
                        Collectors.collectingAndThen(Collectors.averagingInt(Booking::days),
                                average -> Math.round(average * 10) / 10.0)));
    }

    private static Map<String, BigDecimal> spendBy(List<Booking> bookings,
                                                   Function<Booking, String> key) {
        return bookings.stream()
                .filter(NOT_CANCELLED)
                .collect(Collectors.groupingBy(key,
                        Collectors.reducing(BigDecimal.ZERO, Booking::amount, BigDecimal::add)));
    }
}
