package org.delcom.ifs25032springboottelvora.domain.entity;

/** Jenis pencatatan perubahan layanan. Satuan: Rp (pulsa), MB (kuota), hari (masa aktif). */
public enum ActivityType {
    PULSA_IN("Pulsa Bertambah", "Rp"),
    PULSA_OUT("Pulsa Terpakai", "Rp"),
    QUOTA_IN("Kuota Bertambah", "MB"),
    QUOTA_OUT("Kuota Terpakai", "MB"),
    VALIDITY_EXTEND("Perpanjang Masa Aktif", "hari"),
    PACKAGE_ACTIVATION("Aktivasi Paket Data", "MB");

    private final String label;
    private final String unit;

    ActivityType(String label, String unit) {
        this.label = label;
        this.unit = unit;
    }
    public String label() { return label; }
    public String unit() { return unit; }

    /** false untuk jenis yang hanya dibuat otomatis oleh aktivasi paket. */
    public boolean manual() { return this != PACKAGE_ACTIVATION; }
}
