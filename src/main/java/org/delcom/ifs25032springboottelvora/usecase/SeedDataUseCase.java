package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

/** Data contoh awal (idempoten): provider, katalog paket, dan beberapa layanan milik admin. */
public class SeedDataUseCase {
    private final ProviderUseCase providers;
    private final DataPackageUseCase packages;
    private final ServiceLineUseCase lines;
    private final Clock clock;

    public SeedDataUseCase(ProviderUseCase providers, DataPackageUseCase packages, ServiceLineUseCase lines,
                           Clock clock) {
        this.providers = providers;
        this.packages = packages;
        this.lines = lines;
        this.clock = clock;
    }

    public void seed(User admin) throws DomainException {
        if (providers.list().isEmpty()) {
            providers.add("Telkomsel", "TSEL", "188");
            providers.add("Indosat Ooredoo", "ISAT", "185");
            providers.add("XL Axiata", "XL", "817");
            providers.add("Tri", "TRI", "4000");
            providers.add("Smartfren", "SF", "888");
        }
        Map<String, Integer> id = providers.list().stream().collect(Collectors.toMap(Provider::name, Provider::id));
        if (packages.list().isEmpty()) {
            packages.add(id.get("Telkomsel"), "Paket Hemat 3 GB", "3072", "7", "25000");
            packages.add(id.get("Telkomsel"), "Paket Bulanan 20 GB", "20480", "30", "75000");
            packages.add(id.get("Indosat Ooredoo"), "Paket Mingguan 5 GB", "5120", "7", "30000");
            packages.add(id.get("XL Axiata"), "Paket Bulanan 15 GB", "15360", "30", "65000");
            packages.add(id.get("Tri"), "Paket Harian 1 GB", "1024", "1", "6000");
            packages.add(id.get("Smartfren"), "Paket Bulanan 30 GB", "30720", "30", "80000");
        }
        if (lines.list(admin.id()).isEmpty()) {
            LocalDate today = LocalDate.now(clock);
            int u = admin.id();
            lines.add(u, id.get("Telkomsel"), "081200000001", "Kartu Utama", "25000", "10240", "6500", today.plusDays(20), null);
            lines.add(u, id.get("Indosat Ooredoo"), "081500000002", "Modem Rumah", "40000", "51200", "4000", today.plusDays(12), null);
            lines.add(u, id.get("XL Axiata"), "081700000003", "Kartu Kerja", "3500", "15360", "9000", today.plusDays(25), null);
            lines.add(u, id.get("Tri"), "089500000004", "Kartu Cadangan", "15000", "0", "0", today.plusDays(5), null);
            lines.add(u, id.get("Smartfren"), "088100000005", "Kartu Lama", "1000", "5120", "100", today.minusDays(3), null);
        }
    }
}
