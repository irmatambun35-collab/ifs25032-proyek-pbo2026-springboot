package org.delcom.ifs25032springboottelvora.domain.entity;

/** Status pemantauan layanan, diturunkan dari masa aktif, kuota, dan pulsa. */
public enum ServiceStatus {
    ACTIVE("Aktif"), EXPIRING_SOON("Segera Berakhir"), EXPIRED("Kedaluwarsa"),
    QUOTA_LOW("Kuota Menipis"), BALANCE_LOW("Pulsa Menipis");

    private final String label;
    ServiceStatus(String label) { this.label = label; }
    public String label() { return label; }
}
