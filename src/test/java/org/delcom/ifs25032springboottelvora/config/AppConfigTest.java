package org.delcom.ifs25032springboottelvora.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.*;
import org.delcom.ifs25032springboottelvora.usecase.*;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Merakit seluruh bean secara manual pada H2 dan menjalankan seed sampai selesai (uji integrasi ringan). */
class AppConfigTest {
    @TempDir Path tmp;

    @Test
    void wiresEverythingAndSeeds() throws Exception {
        AppConfig cfg = new AppConfig();
        DataSource ds = new DriverManagerDataSource("jdbc:h2:mem:telvora_cfg;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1", "sa", "");
        IUserRepository users = cfg.userRepository(ds);
        IProviderRepository providers = cfg.providerRepository(ds, users);
        IDataPackageRepository packages = cfg.dataPackageRepository(ds, providers);
        IServiceLineRepository lines = cfg.serviceLineRepository(ds, providers);
        IServiceActivityRepository activities = cfg.serviceActivityRepository(ds, lines);
        Clock clock = cfg.clock();
        assertEquals(ZoneId.of("Asia/Jakarta"), clock.getZone());
        IPasswordHasher hasher = cfg.passwordHasher();
        ITelecomAiService ai = cfg.telecomAiService("", "", "");
        assertThrows(ValidationException.class, () -> ai.recommendPackages("x", List.of()));

        AuthUseCase auth = cfg.authUseCase(users, hasher);
        assertNotNull(cfg.userUseCase(users, hasher));
        ProviderUseCase providerUc = cfg.providerUseCase(providers);
        DataPackageUseCase packageUc = cfg.dataPackageUseCase(packages, providers, clock);
        ServiceLineUseCase lineUc = cfg.serviceLineUseCase(lines, activities, providers, packages, clock);
        assertNotNull(cfg.telecomAiUseCase(ai, providerUc, packageUc));
        SeedDataUseCase seed = cfg.seedDataUseCase(providerUc, packageUc, lineUc, clock);
        assertInstanceOf(TelecomPresenter.class, cfg.telecomPresenter());
        FileStorage storage = cfg.fileStorage(tmp.toString());

        ApplicationRunner runner = cfg.seedData(auth, seed, "admin", "admin12345");
        runner.run(null);
        runner.run(null); // idempoten
        var admin = users.findByUsername("admin").orElseThrow();
        assertTrue(admin.isAdmin());
        assertEquals(5, providerUc.list().size());
        assertEquals(5, lineUc.list(admin.id()).size());

        WebMvcConfigurer web = cfg.uploadsMapping(storage);
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class, RETURNS_DEEP_STUBS);
        web.addResourceHandlers(registry);
        verify(registry).addResourceHandler("/uploads/**");
    }
}
