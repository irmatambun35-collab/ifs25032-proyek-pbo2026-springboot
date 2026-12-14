package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.*;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceLineUseCaseTest {
    private static final LocalDate TODAY = Fixture.TODAY;
    private final Fixture f = new Fixture();
    private int tsel;
    private int isat;

    @BeforeEach
    void setUp() throws Exception {
        tsel = f.providerUc.add("Telkomsel", "TSEL", null).id();
        isat = f.providerUc.add("Indosat Ooredoo", "ISAT", null).id();
    }

    private ServiceLine add(int user, int provider, String phone, String label, String bal, String total,
                            String rem, LocalDate until) throws Exception {
        return f.lineUc.add(user, provider, phone, label, bal, total, rem, until, null);
    }

    /** 3 layanan milik user 1: ACTIVE, QUOTA_LOW, EXPIRED. */
    private void seedThree() throws Exception {
        add(1, tsel, "081200000001", "Kartu Utama", "25000", "10240", "6500", TODAY.plusDays(20));
        add(1, isat, "081500000002", "Modem Rumah", "40000", "51200", "4000", TODAY.plusDays(12));
        add(1, tsel, "081700000003", "Kartu Lama", "1000", "1000", "100", TODAY.minusDays(3));
    }

    @Test
    void addNormalizesAndValidates() throws Exception {
        ServiceLine l = f.lineUc.add(1, tsel, "0812-0000 0001", " Utama ", "100", "1024", "512", TODAY, "a.png");
        assertTrue(l.id() > 0);
        assertEquals("081200000001", l.phoneNumber());
        assertEquals("Utama", l.label());
        assertEquals("a.png", l.imagePath());

        assertThrows(ValidationException.class, () -> add(0, tsel, "081200000009", "A", "0", "0", "0", TODAY));
        assertThrows(ValidationException.class, () -> f.lineUc.add(1, null, "081200000009", "A", "0", "0", "0", TODAY, null));
        assertThrows(EntityNotFoundException.class, () -> add(1, 99, "081200000009", "A", "0", "0", "0", TODAY));
        assertThrows(ValidationException.class, () -> f.lineUc.add(1, tsel, null, "A", "0", "0", "0", TODAY, null));
        assertThrows(ValidationException.class, () -> add(1, tsel, "abc", "A", "0", "0", "0", TODAY));
        assertThrows(ValidationException.class, () -> f.lineUc.add(1, tsel, "081200000009", null, "0", "0", "0", TODAY, null));
        assertThrows(ValidationException.class, () -> add(1, tsel, "081200000009", " ", "0", "0", "0", TODAY));
        assertThrows(ValidationException.class, () -> add(1, tsel, "081200000009", "A", "x", "0", "0", TODAY));
        assertThrows(ValidationException.class, () -> add(1, tsel, "081200000009", "A", "0", "-1", "0", TODAY));
        assertThrows(ValidationException.class, () -> add(1, tsel, "081200000009", "A", "0", "10", "11", TODAY));
        assertThrows(ValidationException.class, () -> add(1, tsel, "081200000009", "A", "0", "10", "5", null));
        assertThrows(ValidationException.class, () -> add(1, tsel, "081200000001", "Dup", "0", "0", "0", TODAY));
        assertEquals(2, add(2, tsel, "081200000001", "User lain", "0", "0", "0", TODAY).userId());
    }

    @Test
    void updateRules() throws Exception {
        ServiceLine a = f.lineUc.add(1, tsel, "081200000001", "A", "0", "10", "5", TODAY, "lama.png");
        ServiceLine b = add(1, tsel, "081200000002", "B", "0", "10", "5", TODAY);

        ServiceLine keep = f.lineUc.update(1, a.id(), isat, "081200000001", "A2", "10", "20", "15", TODAY.plusDays(1), null);
        assertEquals("lama.png", keep.imagePath());
        assertEquals(isat, keep.providerId());
        assertEquals("A2", f.lineUc.get(1, a.id()).label());
        ServiceLine replaced = f.lineUc.update(1, a.id(), isat, "081200000001", "A2", "10", "20", "15", TODAY, "baru.png");
        assertEquals("baru.png", replaced.imagePath());

        assertThrows(ValidationException.class,
                () -> f.lineUc.update(1, a.id(), tsel, "081200000002", "A", "0", "0", "0", TODAY, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.update(2, a.id(), tsel, "081200000001", "A", "0", "0", "0", TODAY, null));
        assertThrows(EntityNotFoundException.class,
                () -> f.lineUc.update(1, 99, tsel, "081200000001", "A", "0", "0", "0", TODAY, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.update(1, 0, tsel, "081200000001", "A", "0", "0", "0", TODAY, null));
        assertEquals("B", f.lineUc.get(1, b.id()).label());
    }

    @Test
    void deleteRemovesActivities() throws Exception {
        ServiceLine a = add(1, tsel, "081200000001", "A", "100", "10", "5", TODAY);
        ServiceLine b = add(1, tsel, "081200000002", "B", "100", "10", "5", TODAY);
        f.lineUc.recordActivity(1, a.id(), ActivityType.PULSA_IN, "10", null, null);
        f.lineUc.recordActivity(1, b.id(), ActivityType.PULSA_IN, "10", null, null);
        assertThrows(ValidationException.class, () -> f.lineUc.delete(2, a.id()));
        assertThrows(EntityNotFoundException.class, () -> f.lineUc.delete(1, 99));
        f.lineUc.delete(1, a.id());
        assertEquals(1, f.lineUc.list(1).size());
        assertEquals(1, f.lineUc.listActivities(1).size());
        assertEquals(b.id(), f.lineUc.listActivities(1).get(0).serviceLineId());
    }

    @Test
    void searchFilterSort() throws Exception {
        seedThree();
        assertEquals(3, f.lineUc.list(1).size());
        assertEquals(List.of("Kartu Lama", "Modem Rumah", "Kartu Utama"),
                f.lineUc.list(1, null, null, null).stream().map(ServiceLine::label).toList());
        assertEquals(List.of("Kartu Utama"), labels(f.lineUc.list(1, " UTAMA ", ServiceStatusFilter.ALL, ServiceSortOption.NEWEST_FIRST)));
        assertEquals(List.of("Modem Rumah"), labels(f.lineUc.list(1, "0815", ServiceStatusFilter.ALL, ServiceSortOption.NEWEST_FIRST)));
        assertEquals(List.of("Modem Rumah"), labels(f.lineUc.list(1, "indosat", ServiceStatusFilter.ALL, ServiceSortOption.NEWEST_FIRST)));
        assertTrue(f.lineUc.list(1, "zzz", ServiceStatusFilter.ALL, ServiceSortOption.NEWEST_FIRST).isEmpty());
        assertEquals(List.of("Kartu Lama"), labels(f.lineUc.list(1, "", ServiceStatusFilter.EXPIRED, ServiceSortOption.NEWEST_FIRST)));
        assertEquals(List.of("Kartu Lama", "Modem Rumah", "Kartu Utama"),
                labels(f.lineUc.list(1, null, ServiceStatusFilter.ALL, ServiceSortOption.ACTIVE_UNTIL_ASC)));
        assertTrue(f.lineUc.list(2).isEmpty());
    }

    private static List<String> labels(List<ServiceLine> items) { return items.stream().map(ServiceLine::label).toList(); }

    @Test
    void statusHelpersAndSummary() throws Exception {
        assertEquals(new ServiceLineUseCase.Summary(0, 0, 0, 0, 0), f.lineUc.summary(1));
        seedThree();
        List<ServiceLine> items = f.lineUc.list(1, null, ServiceStatusFilter.ALL, ServiceSortOption.OLDEST_FIRST);
        assertEquals(ServiceStatus.ACTIVE, f.lineUc.statusOf(items.get(0)));
        assertEquals(ServiceStatus.QUOTA_LOW, f.lineUc.statusOf(items.get(1)));
        assertEquals(-3, f.lineUc.daysLeftOf(items.get(2)));

        ServiceLineUseCase.Summary s = f.lineUc.summary(1);
        assertEquals(3, s.totalLines());
        assertEquals(66_000, s.totalBalance());
        assertEquals(10_600, s.totalQuotaRemainingMb());
        assertEquals(0, s.expiringSoon());
        assertEquals(2, s.needAttention());

        add(1, tsel, "081700000004", "Cadangan", "20000", "0", "0", TODAY.plusDays(3));
        s = f.lineUc.summary(1);
        assertEquals(1, s.expiringSoon());
        assertEquals(3, s.needAttention());
    }

    @Test
    void recordPulsaAndQuota() throws Exception {
        ServiceLine l = add(1, tsel, "081200000001", "A", "25000", "10240", "6500", TODAY.plusDays(20));
        int id = l.id();

        ServiceActivity in = f.lineUc.recordActivity(1, id, ActivityType.PULSA_IN, "5000", " isi ulang ", "bukti.png");
        assertEquals("isi ulang", in.note());
        assertEquals("bukti.png", in.proofPath());
        assertEquals(30_000, f.lineUc.get(1, id).balance());
        f.lineUc.recordActivity(1, id, ActivityType.PULSA_OUT, "1000", "  ", null);
        assertNull(f.lineUc.listActivities(1).get(0).note());
        assertEquals(29_000, f.lineUc.get(1, id).balance());
        ValidationException e = assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, id, ActivityType.PULSA_OUT, "99999", null, null));
        assertTrue(e.getMessage().contains("tersisa 29000"));

        f.lineUc.recordActivity(1, id, ActivityType.QUOTA_IN, "1000", null, null);
        assertEquals(11_240, f.lineUc.get(1, id).quotaTotalMb());
        assertEquals(7_500, f.lineUc.get(1, id).quotaRemainingMb());
        f.lineUc.recordActivity(1, id, ActivityType.QUOTA_OUT, "500", null, null);
        assertEquals(7_000, f.lineUc.get(1, id).quotaRemainingMb());
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, id, ActivityType.QUOTA_OUT, "99999", null, null));
        assertEquals(7_000, f.lineUc.get(1, id).quotaRemainingMb());
        assertEquals(4, f.lineUc.listActivities(1).size());
    }

    @Test
    void recordValidityAndGuards() throws Exception {
        ServiceLine active = add(1, tsel, "081200000001", "A", "0", "0", "0", TODAY.plusDays(20));
        ServiceLine expired = add(1, tsel, "081200000002", "B", "0", "0", "0", TODAY.minusDays(3));
        f.lineUc.recordActivity(1, active.id(), ActivityType.VALIDITY_EXTEND, "10", null, null);
        assertEquals(TODAY.plusDays(30), f.lineUc.get(1, active.id()).activeUntil());
        f.lineUc.recordActivity(1, expired.id(), ActivityType.VALIDITY_EXTEND, "10", null, null);
        assertEquals(TODAY.plusDays(10), f.lineUc.get(1, expired.id()).activeUntil());
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, active.id(), ActivityType.VALIDITY_EXTEND, "3651", null, null));

        assertThrows(ValidationException.class, () -> f.lineUc.recordActivity(1, active.id(), null, "1", null, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, active.id(), ActivityType.PACKAGE_ACTIVATION, "1", null, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, active.id(), ActivityType.PULSA_IN, "0", null, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, active.id(), ActivityType.PULSA_IN, "abc", null, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(2, active.id(), ActivityType.PULSA_IN, "1", null, null));
        assertThrows(ValidationException.class,
                () -> f.lineUc.recordActivity(1, 0, ActivityType.PULSA_IN, "1", null, null));
    }

    @Test
    void activatePackage() throws Exception {
        ServiceLine active = add(1, tsel, "081200000001", "A", "5000", "1000", "100", TODAY.plusDays(20));
        ServiceLine expired = add(1, tsel, "081200000002", "B", "5000", "0", "0", TODAY.minusDays(3));
        DataPackage pkg = f.packageUc.add(tsel, "Hemat 3 GB", "3072", "7", "25000");
        DataPackage other = f.packageUc.add(isat, "Mingguan", "5120", "7", "30000");

        ServiceActivity act = f.lineUc.activatePackage(1, active.id(), pkg.id());
        assertEquals(ActivityType.PACKAGE_ACTIVATION, act.type());
        assertEquals(3072, act.amount());
        assertEquals("Paket Hemat 3 GB (7 hari)", act.note());
        ServiceLine after = f.lineUc.get(1, active.id());
        assertEquals(4072, after.quotaTotalMb());
        assertEquals(3172, after.quotaRemainingMb());
        assertEquals(5000, after.balance());
        assertEquals(TODAY.plusDays(27), after.activeUntil());

        f.lineUc.activatePackage(1, expired.id(), pkg.id());
        assertEquals(TODAY.plusDays(7), f.lineUc.get(1, expired.id()).activeUntil());

        assertThrows(ValidationException.class, () -> f.lineUc.activatePackage(1, active.id(), null));
        assertThrows(EntityNotFoundException.class, () -> f.lineUc.activatePackage(1, active.id(), 99));
        assertThrows(ValidationException.class, () -> f.lineUc.activatePackage(1, active.id(), other.id()));
        assertThrows(ValidationException.class, () -> f.lineUc.activatePackage(2, active.id(), pkg.id()));
    }
}
