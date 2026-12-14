package org.delcom.ifs25032springboottelvora.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.adapter.ai.InMemoryTelecomAiService;
import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25032springboottelvora.domain.entity.ActivityType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class PresenterAndSecurityTest {
    private final TelecomPresenter p = new TelecomPresenter();

    @Test
    void moneyAndPrice() {
        assertEquals("Rp 15.000", p.money(15_000));
        assertEquals("-", p.price(0));
        assertEquals("Rp 5.000", p.price(5_000));
    }

    @Test
    void quota() {
        assertEquals("500 MB", p.quota(500));
        assertEquals("1,50 GB", p.quota(1536));
        assertEquals("1,00 GB", p.quota(1024));
        assertEquals("512 MB / 1,00 GB", p.quotaOf(512, 1024));
    }

    @Test
    void datesAndDays() {
        String d = p.date(LocalDate.of(2027, 3, 12));
        assertTrue(d.startsWith("12 ") && d.endsWith("2027"));
        assertTrue(p.dateTime(LocalDateTime.of(2026, 12, 9, 9, 5)).endsWith("09:05"));
        assertEquals("Lewat 2 hari", p.daysLeft(-2));
        assertEquals("Berakhir hari ini", p.daysLeft(0));
        assertEquals("3 hari lagi", p.daysLeft(3));
    }

    @Test
    void amountByUnit() {
        assertEquals("Rp 15.000", p.amount(ActivityType.PULSA_IN, 15_000));
        assertEquals("500 MB", p.amount(ActivityType.QUOTA_OUT, 500));
        assertEquals("7 hari", p.amount(ActivityType.VALIDITY_EXTEND, 7));
    }

    @Test
    void bcryptIsSaltedAndVerifies() {
        BCryptPasswordHasher h = new BCryptPasswordHasher();
        String a = h.hash("rahasia123");
        String b = h.hash("rahasia123");
        assertNotEquals(a, b);
        assertTrue(a.startsWith("$2"));
        assertTrue(h.matches("rahasia123", a));
        assertFalse(h.matches("salah", a));
    }

    @Test
    void inMemoryAiStub() {
        assertEquals(2, new InMemoryTelecomAiService().recommendPackages("x", List.of()).size());
    }
}
