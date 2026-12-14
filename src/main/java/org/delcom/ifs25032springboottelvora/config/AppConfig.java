package org.delcom.ifs25032springboottelvora.config;

import org.delcom.ifs25032springboottelvora.adapter.ai.OpenAiTelecomService;
import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.adapter.repository.*;
import org.delcom.ifs25032springboottelvora.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.repository.*;
import org.delcom.ifs25032springboottelvora.usecase.*;
import java.time.Clock;
import java.time.ZoneId;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Composition root: satu-satunya tempat yang merangkai port ke adapter dan use case. */
@Configuration
public class AppConfig {
    /** Bean pertama: memastikan skema database ada sebelum repository lain dipakai. */
    @Bean
    public IUserRepository userRepository(DataSource ds) {
        SchemaInitializer.initialize(ds);
        return new JdbcUserRepository(ds);
    }

    @Bean
    public IProviderRepository providerRepository(DataSource ds, IUserRepository schemaReady) {
        return new JdbcProviderRepository(ds);
    }

    @Bean
    public IDataPackageRepository dataPackageRepository(DataSource ds, IProviderRepository providersFirst) {
        return new JdbcDataPackageRepository(ds);
    }

    @Bean
    public IServiceLineRepository serviceLineRepository(DataSource ds, IProviderRepository providersFirst) {
        return new JdbcServiceLineRepository(ds);
    }

    @Bean
    public IServiceActivityRepository serviceActivityRepository(DataSource ds, IServiceLineRepository linesFirst) {
        return new JdbcServiceActivityRepository(ds);
    }

    @Bean
    public Clock clock() { return Clock.system(ZoneId.of("Asia/Jakarta")); }

    @Bean
    public IPasswordHasher passwordHasher() { return new BCryptPasswordHasher(); }

    @Bean
    public ITelecomAiService telecomAiService(@Value("${OPENAI_ENDPOINT:}") String endpoint,
                                              @Value("${OPENAI_KEY:}") String key,
                                              @Value("${OPENAI_MODEL:}") String model) {
        return new OpenAiTelecomService(endpoint, key, model);
    }

    @Bean public AuthUseCase authUseCase(IUserRepository r, IPasswordHasher h) { return new AuthUseCase(r, h); }
    @Bean public UserUseCase userUseCase(IUserRepository r, IPasswordHasher h) { return new UserUseCase(r, h); }
    @Bean public ProviderUseCase providerUseCase(IProviderRepository r) { return new ProviderUseCase(r); }

    @Bean
    public DataPackageUseCase dataPackageUseCase(IDataPackageRepository r, IProviderRepository p, Clock c) {
        return new DataPackageUseCase(r, p, c);
    }

    @Bean
    public ServiceLineUseCase serviceLineUseCase(IServiceLineRepository l, IServiceActivityRepository a,
                                                 IProviderRepository p, IDataPackageRepository d, Clock c) {
        return new ServiceLineUseCase(l, a, p, d, c);
    }

    @Bean
    public TelecomAiUseCase telecomAiUseCase(ITelecomAiService ai, ProviderUseCase p, DataPackageUseCase d) {
        return new TelecomAiUseCase(ai, p, d);
    }

    @Bean
    public SeedDataUseCase seedDataUseCase(ProviderUseCase p, DataPackageUseCase d, ServiceLineUseCase l, Clock c) {
        return new SeedDataUseCase(p, d, l, c);
    }

    @Bean public TelecomPresenter telecomPresenter() { return new TelecomPresenter(); }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) { return new FileStorage(uploadDir); }

    /** Seed: admin dari ROOT_* lalu data contoh (provider, paket, layanan). */
    @Bean
    public ApplicationRunner seedData(AuthUseCase auth, SeedDataUseCase seed,
                                      @Value("${app.root-username}") String username,
                                      @Value("${app.root-password}") String password) {
        return args -> seed.seed(auth.ensureRootAdmin(username, password));
    }

    @Bean
    public WebMvcConfigurer uploadsMapping(FileStorage storage) { return new UploadsResourceConfig(storage); }
}
