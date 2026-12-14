package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import org.delcom.ifs25032springboottelvora.domain.repository.IServiceActivityRepository;
import java.util.Comparator;
import java.util.List;

public class ServiceActivityRepository extends InMemoryRepository<ServiceActivity>
        implements IServiceActivityRepository {
    @Override protected int idOf(ServiceActivity a) { return a.id(); }
    @Override protected ServiceActivity withId(ServiceActivity a, int id) { return a.withId(id); }

    @Override
    public synchronized List<ServiceActivity> findByUserId(int userId) {
        return store.values().stream().filter(a -> a.userId() == userId)
                .sorted(Comparator.comparing(ServiceActivity::createdAt).thenComparingInt(ServiceActivity::id).reversed())
                .toList();
    }

    @Override
    public synchronized void deleteByServiceLineId(int serviceLineId) {
        store.values().removeIf(a -> a.serviceLineId() == serviceLineId);
    }
}
