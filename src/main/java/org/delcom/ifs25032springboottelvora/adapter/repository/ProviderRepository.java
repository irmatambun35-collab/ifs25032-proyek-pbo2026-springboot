package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.repository.IProviderRepository;
import java.util.Optional;

public class ProviderRepository extends InMemoryRepository<Provider> implements IProviderRepository {
    @Override protected int idOf(Provider p) { return p.id(); }
    @Override protected Provider withId(Provider p, int id) { return p.withId(id); }

    @Override
    public synchronized Optional<Provider> findByName(String name) {
        return store.values().stream().filter(p -> p.name().equalsIgnoreCase(name)).findFirst();
    }
}
