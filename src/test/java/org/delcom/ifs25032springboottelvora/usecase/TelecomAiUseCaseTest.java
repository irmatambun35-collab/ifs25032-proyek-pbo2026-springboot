package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.adapter.ai.InMemoryTelecomAiService;
import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.ITelecomAiService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TelecomAiUseCaseTest {
    private final Fixture f = new Fixture();
    private final TelecomAiUseCase ai = new TelecomAiUseCase(new InMemoryTelecomAiService(), f.providerUc, f.packageUc);

    @BeforeEach
    void setUp() throws Exception {
        f.providerUc.add("Telkomsel", "TSEL", null);
        f.providerUc.add("Indosat Ooredoo", "ISAT", null);
    }

    @Test
    void generateValidatesPrompt() throws Exception {
        assertEquals(2, ai.generate("  paket bulanan ").size());
        assertThrows(ValidationException.class, () -> ai.generate(null));
        assertThrows(ValidationException.class, () -> ai.generate("  "));
    }

    @Test
    void generatePassesProviderNamesAndRejectsEmptyResult() throws Exception {
        List<String> seen = new ArrayList<>();
        ITelecomAiService empty = (prompt, names) -> {
            seen.addAll(names);
            return List.of();
        };
        TelecomAiUseCase uc = new TelecomAiUseCase(empty, f.providerUc, f.packageUc);
        assertThrows(ValidationException.class, () -> uc.generate("x"));
        assertEquals(List.of("Indosat Ooredoo", "Telkomsel"), seen);
    }

    @Test
    void saveRecommendationsSkipsUnknownAndDuplicates() throws Exception {
        List<AiPackageRecommendation> items = ai.generate("x");
        assertEquals(2, ai.saveRecommendations(items));
        assertEquals(2, f.packageUc.list().size());
        assertThrows(ValidationException.class, () -> ai.saveRecommendations(items));

        List<AiPackageRecommendation> mixed = List.of(
                new AiPackageRecommendation("Provider Asing", "X", 1024, 7, ""),
                new AiPackageRecommendation(" telkomsel ", "Paket Baru", 2048, 14, "alasan"));
        assertEquals(1, ai.saveRecommendations(mixed));
        assertThrows(ValidationException.class, () -> ai.saveRecommendations(
                List.of(new AiPackageRecommendation("Provider Asing", "X", 1024, 7, ""))));
    }
}
