package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.ITelecomAiService;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TelecomAiUseCase {
    private final ITelecomAiService ai;
    private final ProviderUseCase providers;
    private final DataPackageUseCase packages;

    public TelecomAiUseCase(ITelecomAiService ai, ProviderUseCase providers, DataPackageUseCase packages) {
        this.ai = ai;
        this.providers = providers;
        this.packages = packages;
    }

    public List<AiPackageRecommendation> generate(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) throw new ValidationException("Prompt wajib diisi");
        List<String> names = providers.list().stream().map(Provider::name).toList();
        List<AiPackageRecommendation> result = ai.recommendPackages(prompt.strip(), names);
        if (result.isEmpty()) throw new ValidationException("AI tidak menghasilkan rekomendasi");
        return result;
    }

    /** Menyimpan rekomendasi ke katalog paket; provider tidak dikenal atau paket yang sudah ada dilewati. */
    public int saveRecommendations(List<AiPackageRecommendation> items) throws DomainException {
        Map<String, Provider> byName = providers.list().stream()
                .collect(Collectors.toMap(p -> p.name().toLowerCase(), Function.identity()));
        int saved = 0;
        for (AiPackageRecommendation item : items) {
            Provider p = byName.get(item.providerName().strip().toLowerCase());
            if (p == null) continue;
            boolean exists = packages.listByProvider(p.id()).stream()
                    .anyMatch(x -> x.name().equalsIgnoreCase(item.name()));
            if (exists) continue;
            packages.add(p.id(), item.name(), String.valueOf(item.quotaMb()),
                    String.valueOf(item.validityDays()), "0");
            saved++;
        }
        if (saved == 0) throw new ValidationException("Tidak ada rekomendasi baru yang dapat disimpan");
        return saved;
    }
}
