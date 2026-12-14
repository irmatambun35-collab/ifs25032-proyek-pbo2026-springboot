package org.delcom.ifs25032springboottelvora.domain.entity;

import java.time.LocalDate;

public enum ServiceStatusFilter {
    ALL("Semua status"), ACTIVE("Aktif"), EXPIRING_SOON("Segera Berakhir"), EXPIRED("Kedaluwarsa"),
    QUOTA_LOW("Kuota Menipis"), BALANCE_LOW("Pulsa Menipis");

    private final String label;
    ServiceStatusFilter(String label) { this.label = label; }
    public String label() { return label; }

    public boolean matches(ServiceLine line, LocalDate today) {
        return this == ALL || line.status(today).name().equals(name());
    }
}
