package org.delcom.ifs25032springboottelvora.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainTest {
    static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    static ServiceLine line(int id, long balance, long total, long remaining, LocalDate until) {
        return new ServiceLine(id, 1, 1, "08120000000" + id, "Layanan " + id, balance, total, remaining, until,
                null, LocalDateTime.of(2026, 12, id, 10, 0));
    }

    @Test
    void statusRules() {
        assertEquals(ServiceStatus.EXPIRED, line(1, 50_000, 1000, 900, TODAY.minusDays(1)).status(TODAY));
        assertEquals(ServiceStatus.EXPIRING_SOON, line(1, 50_000, 1000, 900, TODAY).status(TODAY));
        assertEquals(ServiceStatus.EXPIRING_SOON, line(1, 50_000, 1000, 900, TODAY.plusDays(7)).status(TODAY));
        assertEquals(ServiceStatus.QUOTA_LOW, line(1, 50_000, 1000, 200, TODAY.plusDays(8)).status(TODAY));
        assertEquals(ServiceStatus.BALANCE_LOW, line(1, 4_999, 1000, 900, TODAY.plusDays(30)).status(TODAY));
        assertEquals(ServiceStatus.BALANCE_LOW, line(1, 0, 0, 0, TODAY.plusDays(30)).status(TODAY));
        assertEquals(ServiceStatus.ACTIVE, line(1, 5_000, 1000, 900, TODAY.plusDays(30)).status(TODAY));
    }

    @Test
    void daysLeftWithIdAndAdjusted() {
        ServiceLine l = line(1, 100, 10, 5, TODAY.plusDays(10));
        assertEquals(10, l.daysLeft(TODAY));
        assertEquals(-2, line(1, 100, 10, 5, TODAY.minusDays(2)).daysLeft(TODAY));
        assertEquals(9, l.withId(9).id());
        LocalDateTime at = LocalDateTime.of(2027, 1, 1, 0, 0);
        ServiceLine a = l.adjusted(1, 2, 3, TODAY, at);
        assertEquals(1, a.balance());
        assertEquals(2, a.quotaTotalMb());
        assertEquals(3, a.quotaRemainingMb());
        assertEquals(TODAY, a.activeUntil());
        assertEquals(at, a.updatedAt());
        assertEquals(l.phoneNumber(), a.phoneNumber());
    }

    @Test
    void statusFilter() {
        ServiceLine expired = line(1, 50_000, 1000, 900, TODAY.minusDays(1));
        ServiceLine active = line(2, 50_000, 1000, 900, TODAY.plusDays(30));
        assertTrue(ServiceStatusFilter.ALL.matches(expired, TODAY));
        assertTrue(ServiceStatusFilter.EXPIRED.matches(expired, TODAY));
        assertFalse(ServiceStatusFilter.EXPIRED.matches(active, TODAY));
        assertTrue(ServiceStatusFilter.ACTIVE.matches(active, TODAY));
        for (ServiceStatusFilter f : ServiceStatusFilter.values()) assertFalse(f.label().isBlank());
        for (ServiceStatus s : ServiceStatus.values()) assertFalse(s.label().isBlank());
    }

    private static List<Integer> ids(ServiceSortOption option, List<ServiceLine> items) {
        return items.stream().sorted(option.comparator()).map(ServiceLine::id).toList();
    }

    @Test
    void sortOptions() {
        ServiceLine a = new ServiceLine(1, 1, 1, "081200000001", "bravo", 100, 1000, 500, TODAY.plusDays(10),
                null, LocalDateTime.of(2026, 12, 1, 10, 0));
        ServiceLine b = new ServiceLine(2, 1, 1, "081200000002", "Alpha", 300, 1000, 100, TODAY.plusDays(30),
                null, LocalDateTime.of(2026, 12, 2, 10, 0));
        ServiceLine c = new ServiceLine(3, 1, 1, "081200000003", "charlie", 200, 1000, 900, TODAY.plusDays(5),
                null, LocalDateTime.of(2026, 12, 3, 10, 0));
        List<ServiceLine> all = List.of(a, b, c);
        assertEquals(List.of(3, 2, 1), ids(ServiceSortOption.NEWEST_FIRST, all));
        assertEquals(List.of(1, 2, 3), ids(ServiceSortOption.OLDEST_FIRST, all));
        assertEquals(List.of(3, 1, 2), ids(ServiceSortOption.ACTIVE_UNTIL_ASC, all));
        assertEquals(List.of(2, 1, 3), ids(ServiceSortOption.QUOTA_ASC, all));
        assertEquals(List.of(2, 3, 1), ids(ServiceSortOption.BALANCE_DESC, all));
        assertEquals(List.of(2, 1, 3), ids(ServiceSortOption.LABEL_AZ, all));
        for (ServiceSortOption o : ServiceSortOption.values()) assertFalse(o.label().isBlank());
    }

    @Test
    void activityType() {
        assertTrue(ActivityType.PULSA_IN.manual());
        assertFalse(ActivityType.PACKAGE_ACTIVATION.manual());
        assertEquals("Rp", ActivityType.PULSA_OUT.unit());
        assertEquals("hari", ActivityType.VALIDITY_EXTEND.unit());
        for (ActivityType t : ActivityType.values()) assertFalse(t.label().isBlank());
    }

    @Test
    void recordsWithMethods() {
        User u = new User(0, "budi", "h", "Budi", Role.USER, null);
        assertEquals(5, u.withId(5).id());
        assertEquals("Budi S", u.withFullName("Budi S").fullName());
        assertEquals("x", u.withPasswordHash("x").passwordHash());
        assertEquals("p.png", u.withPhotoPath("p.png").photoPath());
        assertFalse(u.isAdmin());
        assertTrue(u.withId(1).role() == Role.USER);
        assertTrue(new User(1, "a", "h", "A", Role.ADMIN, null).isAdmin());
        assertEquals(3, new Provider(0, "Telkomsel", "TSEL", null).withId(3).id());
        assertEquals(4, new DataPackage(0, 1, "P", 1024, 7, 0, LocalDateTime.now()).withId(4).id());
        assertEquals(6, new ServiceActivity(0, 1, 1, ActivityType.PULSA_IN, 5, null, null, LocalDateTime.now())
                .withId(6).id());
    }
}
