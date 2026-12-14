package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.IDataPackageRepository;
import org.delcom.ifs25032springboottelvora.domain.repository.IProviderRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class DataPackageUseCase {
    public static final long MAX_VALIDITY_DAYS = 3650;
    private static final Comparator<DataPackage> NEWEST =
            Comparator.comparing(DataPackage::updatedAt).thenComparingInt(DataPackage::id).reversed();

    private final IDataPackageRepository packages;
    private final IProviderRepository providers;
    private final Clock clock;

    public DataPackageUseCase(IDataPackageRepository packages, IProviderRepository providers, Clock clock) {
        this.packages = packages;
        this.providers = providers;
        this.clock = clock;
    }

    public List<DataPackage> list() { return packages.findAll().stream().sorted(NEWEST).toList(); }

    public List<DataPackage> listByProvider(int providerId) {
        return packages.findByProviderId(providerId).stream().sorted(NEWEST).toList();
    }

    public DataPackage add(Integer providerId, String name, String quotaMbText, String validityDaysText,
                           String priceText) throws DomainException {
        return packages.save(build(0, providerId, name, quotaMbText, validityDaysText, priceText));
    }

    public DataPackage update(int id, Integer providerId, String name, String quotaMbText,
                              String validityDaysText, String priceText) throws DomainException {
        packages.findById(id).orElseThrow(() -> new EntityNotFoundException("Paket data", id));
        return packages.save(build(id, providerId, name, quotaMbText, validityDaysText, priceText));
    }

    public void delete(int id) throws DomainException {
        if (id <= 0) throw new ValidationException("ID paket tidak valid");
        if (!packages.deleteById(id)) throw new EntityNotFoundException("Paket data", id);
    }

    private DataPackage build(int id, Integer providerId, String name, String quotaMbText,
                              String validityDaysText, String priceText) throws DomainException {
        if (providerId == null) throw new ValidationException("Provider wajib dipilih");
        providers.findById(providerId).orElseThrow(() -> new EntityNotFoundException("Provider", providerId));
        if (name == null || name.isBlank()) throw new ValidationException("Nama paket wajib diisi");
        long quota = Parsers.positive(quotaMbText, "Kuota (MB)");
        long days = Parsers.positive(validityDaysText, "Masa aktif (hari)");
        if (days > MAX_VALIDITY_DAYS) throw new ValidationException("Masa aktif maksimal " + MAX_VALIDITY_DAYS + " hari");
        long price = Parsers.nonNegative(priceText, "Harga referensi");
        return new DataPackage(id, providerId, name.strip(), quota, (int) days, price, LocalDateTime.now(clock));
    }
}
