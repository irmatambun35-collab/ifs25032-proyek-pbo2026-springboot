package org.delcom.ifs25032springboottelvora.adapter.ai;

import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.repository.ITelecomAiService;
import java.util.List;

/** Stub deterministik untuk unit test (tanpa jaringan). */
public class InMemoryTelecomAiService implements ITelecomAiService {
    @Override
    public List<AiPackageRecommendation> recommendPackages(String prompt, List<String> providerNames) {
        return List.of(
                new AiPackageRecommendation("Telkomsel", "Paket Rekomendasi 8 GB", 8192, 30, "Cocok untuk streaming ringan"),
                new AiPackageRecommendation("Indosat Ooredoo", "Paket Rekomendasi 4 GB", 4096, 14, "Pemakaian harian sedang"));
    }
}
