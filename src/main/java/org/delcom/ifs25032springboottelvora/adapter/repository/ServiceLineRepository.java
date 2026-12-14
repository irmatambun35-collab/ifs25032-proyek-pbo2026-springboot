package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceSortOption;
import org.delcom.ifs25032springboottelvora.domain.repository.IServiceLineRepository;
import java.util.List;

public class ServiceLineRepository extends InMemoryRepository<ServiceLine> implements IServiceLineRepository {
    @Override protected int idOf(ServiceLine l) { return l.id(); }
    @Override protected ServiceLine withId(ServiceLine l, int id) { return l.withId(id); }

    @Override
    public synchronized List<ServiceLine> findByUserId(int userId) {
        return store.values().stream().filter(l -> l.userId() == userId)
                .sorted(ServiceSortOption.NEWEST_FIRST.comparator()).toList();
    }
}
