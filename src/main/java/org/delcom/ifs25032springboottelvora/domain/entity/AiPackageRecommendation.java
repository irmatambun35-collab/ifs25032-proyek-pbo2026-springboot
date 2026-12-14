package org.delcom.ifs25032springboottelvora.domain.entity;

/** Rekomendasi paket data dari AI (belum disimpan ke katalog). quotaMb dalam megabyte. */
public record AiPackageRecommendation(String providerName, String name, long quotaMb, int validityDays,
                                      String reason) {}
