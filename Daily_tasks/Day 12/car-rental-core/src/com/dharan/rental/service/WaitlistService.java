package com.dharan.rental.service;

import com.dharan.rental.model.Customer;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class WaitlistService {

    public record Entry(Customer customer, LocalDate start, LocalDate end) {
    }

    private final Deque<Entry> queue = new ArrayDeque<>();

    public int join(Customer customer, LocalDate start, LocalDate end) {
        queue.addLast(new Entry(customer, start, end));
        return queue.size();
    }

    public List<Entry> entries() {
        return new ArrayList<>(queue);
    }
}
