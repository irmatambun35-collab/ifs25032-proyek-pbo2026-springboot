package org.delcom.ifs25032springboottelvora.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Satu layanan telekomunikasi yang dipantau (nomor/kartu/modem): info pulsa, kuota data, dan masa aktif.
 * Pulsa hanyalah informasi saldo layanan, bukan dompet digital.
 */
public record ServiceLine(int id, int userId, int providerId, String phoneNumber, String label,
                          long balance, long quotaTotalMb, long quotaRemainingMb, LocalDate activeUntil,
                          String imagePath, LocalDateTime updatedAt) {
    public static final int EXPIRING_DAYS = 7;
    public static final int LOW_QUOTA_PERCENT = 20;
    public static final long LOW_BALANCE = 5_000;

    public ServiceLine withId(int newId) {
        return new ServiceLine(newId, userId, providerId, phoneNumber, label, balance, quotaTotalMb,
                quotaRemainingMb, activeUntil, imagePath, updatedAt);
    }

    public ServiceLine adjusted(long newBalance, long newTotal, long newRemaining, LocalDate newUntil,
                                LocalDateTime at) {
        return new ServiceLine(id, userId, providerId, phoneNumber, label, newBalance, newTotal, newRemaining,
                newUntil, imagePath, at);
    }

    /** Sisa hari masa aktif (negatif = sudah lewat). */
    public long daysLeft(LocalDate today) { return ChronoUnit.DAYS.between(today, activeUntil); }

    public ServiceStatus status(LocalDate today) {
        long days = daysLeft(today);
        if (days < 0) return ServiceStatus.EXPIRED;
        if (days <= EXPIRING_DAYS) return ServiceStatus.EXPIRING_SOON;
        if (quotaTotalMb > 0 && quotaRemainingMb * 100 <= quotaTotalMb * LOW_QUOTA_PERCENT)
            return ServiceStatus.QUOTA_LOW;
        if (balance < LOW_BALANCE) return ServiceStatus.BALANCE_LOW;
        return ServiceStatus.ACTIVE;
    }
}
