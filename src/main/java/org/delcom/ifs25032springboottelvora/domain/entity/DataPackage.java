package org.delcom.ifs25032springboottelvora.domain.entity;

import java.time.LocalDateTime;

/** Katalog informasi paket data milik sebuah provider. referencePrice hanya informasi (0 = belum diketahui). */
public record DataPackage(int id, int providerId, String name, long quotaMb, int validityDays,
                          long referencePrice, LocalDateTime updatedAt) {
    public DataPackage withId(int newId) {
        return new DataPackage(newId, providerId, name, quotaMb, validityDays, referencePrice, updatedAt);
    }
}
