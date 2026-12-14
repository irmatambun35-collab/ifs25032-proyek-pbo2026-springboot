package org.delcom.ifs25032springboottelvora.domain.entity;

import java.time.LocalDateTime;

/** Riwayat perubahan pada sebuah layanan. amount memakai satuan sesuai {@link ActivityType#unit()}. */
public record ServiceActivity(int id, int serviceLineId, int userId, ActivityType type, long amount,
                              String note, String proofPath, LocalDateTime createdAt) {
    public ServiceActivity withId(int newId) {
        return new ServiceActivity(newId, serviceLineId, userId, type, amount, note, proofPath, createdAt);
    }
}
