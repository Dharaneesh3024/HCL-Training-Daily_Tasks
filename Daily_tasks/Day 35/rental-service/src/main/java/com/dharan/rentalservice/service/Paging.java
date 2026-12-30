package com.dharan.rentalservice.service;

import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Paging {

    private static final int MAX_PAGE_SIZE = 50;

    private Paging() {
    }

    static PageRequest of(int page, int size, String sortBy, String dir, Map<String, String> fields) {
        String field = fields.get(sortBy);
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE || field == null
                || !(dir.equalsIgnoreCase("asc") || dir.equalsIgnoreCase("desc"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be 0 or more, size 1 to "
                    + MAX_PAGE_SIZE + ", sortBy one of " + fields.keySet() + ", dir asc or desc");
        }
        Sort sort = Sort.by(Sort.Direction.fromString(dir), field);
        if (!field.equals("id")) {
            sort = sort.and(Sort.by("id"));
        }
        return PageRequest.of(page, size, sort);
    }
}
