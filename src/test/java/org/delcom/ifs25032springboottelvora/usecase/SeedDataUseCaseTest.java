package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceStatus;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class SeedDataUseCaseTest {
    private final Fixture f = new Fixture();
    private final SeedDataUseCase seed =
            new SeedDataUseCase(f.providerUc, f.packageUc, f.lineUc, Fixture.CLOCK);

    @Test
    void seedsOnceWithAllStatuses() throws Exception {
        User admin = f.auth.ensureRootAdmin("admin", "admin12345");
        seed.seed(admin);
        assertEquals(5, f.providerUc.list().size());
        assertEquals(6, f.packageUc.list().size());
        Map<String, ServiceStatus> status = f.lineUc.list(admin.id()).stream()
                .collect(Collectors.toMap(ServiceLine::label, f.lineUc::statusOf));
        assertEquals(5, status.size());
        assertEquals(ServiceStatus.ACTIVE, status.get("Kartu Utama"));
        assertEquals(ServiceStatus.QUOTA_LOW, status.get("Modem Rumah"));
        assertEquals(ServiceStatus.BALANCE_LOW, status.get("Kartu Kerja"));
        assertEquals(ServiceStatus.EXPIRING_SOON, status.get("Kartu Cadangan"));
        assertEquals(ServiceStatus.EXPIRED, status.get("Kartu Lama"));

        seed.seed(admin);
        assertEquals(5, f.providerUc.list().size());
        assertEquals(6, f.packageUc.list().size());
        assertEquals(5, f.lineUc.list(admin.id()).size());
    }
}
