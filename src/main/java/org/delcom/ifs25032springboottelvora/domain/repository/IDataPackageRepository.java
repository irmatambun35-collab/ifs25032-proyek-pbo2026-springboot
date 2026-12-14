package org.delcom.ifs25032springboottelvora.domain.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import java.util.List;

public interface IDataPackageRepository extends IRepository<DataPackage, Integer> {
    /** Urut terbaru di atas. */
    List<DataPackage> findByProviderId(int providerId);
}
