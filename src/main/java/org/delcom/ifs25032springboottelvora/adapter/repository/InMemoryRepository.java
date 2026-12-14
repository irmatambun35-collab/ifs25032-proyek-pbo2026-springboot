package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Basis generik in-memory (untuk unit test). */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {
    protected final Map<Integer, T> store = new LinkedHashMap<>();
    private int seq = 0;

    protected abstract int idOf(T entity);
    protected abstract T withId(T entity, int id);

    @Override
    public synchronized T save(T entity) {
        T saved = idOf(entity) == 0 ? withId(entity, ++seq) : entity;
        seq = Math.max(seq, idOf(saved));
        store.put(idOf(saved), saved);
        return saved;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public synchronized List<T> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public synchronized boolean deleteById(Integer id) { return store.remove(id) != null; }
}
