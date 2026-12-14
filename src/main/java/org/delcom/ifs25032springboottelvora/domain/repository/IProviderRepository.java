package org.delcom.ifs25032springboottelvora.domain.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import java.util.Optional;

public interface IProviderRepository extends IRepository<Provider, Integer> {
    /** Pencarian nama tanpa membedakan huruf besar/kecil. */
    Optional<Provider> findByName(String name);
}
