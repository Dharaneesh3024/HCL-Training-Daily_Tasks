package com.dharan.rental.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class InMemoryRepository<T> implements Repository<T, Integer> {

    private final Map<Integer, T> store = new LinkedHashMap<>();
    private final Function<T, Integer> idOf;
    private int lastId;

    public InMemoryRepository(Function<T, Integer> idOf) {
        this.idOf = idOf;
    }

    @Override
    public void save(T item) {
        int id = idOf.apply(item);
        store.put(id, item);
        lastId = Math.max(lastId, id);
    }

    @Override
    public Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public int nextId() {
        return lastId + 1;
    }
}
