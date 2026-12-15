package com.carrental.util;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationUtils {

    private static final int MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String direction,
            Set<String> allowedSortFields) {

        if (page < 0) {
            throw new IllegalArgumentException("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }

        String resolvedSortBy = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
        if (allowedSortFields != null && !allowedSortFields.contains(resolvedSortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field '" + resolvedSortBy + "'. Allowed fields: " + allowedSortFields);
        }

        Sort.Direction sortDirection;
        if (direction == null || direction.isBlank() || "asc".equalsIgnoreCase(direction.trim())) {
            sortDirection = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(direction.trim())) {
            sortDirection = Sort.Direction.DESC;
        } else {
            throw new IllegalArgumentException("Sort direction must be 'asc' or 'desc'");
        }

        return PageRequest.of(page, size, Sort.by(sortDirection, resolvedSortBy));
    }
}
