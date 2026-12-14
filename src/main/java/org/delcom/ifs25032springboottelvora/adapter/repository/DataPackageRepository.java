package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.repository.IDataPackageRepository;
import java.util.Comparator;
import java.util.List;

public class DataPackageRepository extends InMemoryRepository<DataPackage> implements IDataPackageRepository {
    @Override protected int idOf(DataPackage p) { return p.id(); }
    @Override protected DataPackage withId(DataPackage p, int id) { return p.withId(id); }

    @Override
    public synchronized List<DataPackage> findByProviderId(int providerId) {
        return store.values().stream().filter(p -> p.providerId() == providerId)
                .sorted(Comparator.comparing(DataPackage::updatedAt).thenComparingInt(DataPackage::id).reversed())
                .toList();
    }
}
