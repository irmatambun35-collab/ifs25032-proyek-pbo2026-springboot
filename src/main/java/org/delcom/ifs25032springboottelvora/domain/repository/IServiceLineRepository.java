package org.delcom.ifs25032springboottelvora.domain.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import java.util.List;

public interface IServiceLineRepository extends IRepository<ServiceLine, Integer> {
    /** Urut terbaru di atas. */
    List<ServiceLine> findByUserId(int userId);
}
