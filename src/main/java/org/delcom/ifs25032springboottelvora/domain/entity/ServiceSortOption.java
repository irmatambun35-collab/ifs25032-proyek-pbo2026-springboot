package org.delcom.ifs25032springboottelvora.domain.entity;

import java.util.Comparator;

public enum ServiceSortOption {
    NEWEST_FIRST("Terbaru di atas", Comparator.comparing(ServiceLine::updatedAt)
            .thenComparingInt(ServiceLine::id).reversed()),
    OLDEST_FIRST("Terlama di atas", Comparator.comparing(ServiceLine::updatedAt)
            .thenComparingInt(ServiceLine::id)),
    ACTIVE_UNTIL_ASC("Masa aktif terdekat", Comparator.comparing(ServiceLine::activeUntil)),
    QUOTA_ASC("Sisa kuota terkecil", Comparator.comparingLong(ServiceLine::quotaRemainingMb)),
    BALANCE_DESC("Pulsa terbesar", Comparator.comparingLong(ServiceLine::balance).reversed()),
    LABEL_AZ("Nama A-Z", Comparator.comparing(ServiceLine::label, String.CASE_INSENSITIVE_ORDER));

    private final String label;
    private final Comparator<ServiceLine> comparator;

    ServiceSortOption(String label, Comparator<ServiceLine> comparator) {
        this.label = label;
        this.comparator = comparator;
    }
    public String label() { return label; }
    public Comparator<ServiceLine> comparator() { return comparator; }
}
