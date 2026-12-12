package com.dharan.aivalidation.drafts;

import com.dharan.aivalidation.model.Booking;
import com.dharan.aivalidation.model.BookingStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class DraftReports {

    private DraftReports() {
    }

    public static Map<String, BigDecimal> revenueByBranch(List<Booking> bookings) {
        return bookings.stream()
                .collect(Collectors.groupingBy(Booking::branch,
                        Collectors.reducing(BigDecimal.ZERO, Booking::amount, BigDecimal::add)));
    }

    public static List<String> topCustomers(List<Booking> bookings, int limit) {
        List<String> names = new ArrayList<>();
        bookings.stream()
                .filter(b -> b.status() != BookingStatus.CANCELLED)
                .collect(Collectors.groupingBy(Booking::customer,
                        Collectors.reducing(BigDecimal.ZERO, Booking::amount, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(limit)
                .forEach(entry -> names.add(entry.getKey()));
        return names;
    }

    public static Map<String, Double> averageDaysByCategory(List<Booking> bookings) {
        return bookings.stream()
                .filter(b -> b.status() == BookingStatus.COMPLETED)
                .collect(Collectors.toMap(Booking::category, b -> (double) b.days()));
    }
}
