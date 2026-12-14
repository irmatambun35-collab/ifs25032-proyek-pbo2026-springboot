package org.delcom.ifs25032springboottelvora.domain.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import java.util.List;

public interface IServiceActivityRepository extends IRepository<ServiceActivity, Integer> {
    /** Urut terbaru di atas. */
    List<ServiceActivity> findByUserId(int userId);

    void deleteByServiceLineId(int serviceLineId);
}
