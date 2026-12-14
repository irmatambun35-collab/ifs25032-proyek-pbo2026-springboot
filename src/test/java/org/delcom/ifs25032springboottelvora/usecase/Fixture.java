package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.adapter.repository.*;
import org.delcom.ifs25032springboottelvora.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25032springboottelvora.domain.repository.IPasswordHasher;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Perakitan use case dengan repository in-memory dan jam tetap (2026-12-09, Asia/Jakarta). */
final class Fixture {
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-09T03:00:00Z"), ZoneId.of("Asia/Jakarta"));
    static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    final UserRepository userRepo = new UserRepository();
    final ProviderRepository providerRepo = new ProviderRepository();
    final DataPackageRepository packageRepo = new DataPackageRepository();
    final ServiceLineRepository lineRepo = new ServiceLineRepository();
    final ServiceActivityRepository activityRepo = new ServiceActivityRepository();
    final IPasswordHasher hasher = new BCryptPasswordHasher();

    final AuthUseCase auth = new AuthUseCase(userRepo, hasher);
    final UserUseCase userUc = new UserUseCase(userRepo, hasher);
    final ProviderUseCase providerUc = new ProviderUseCase(providerRepo);
    final DataPackageUseCase packageUc = new DataPackageUseCase(packageRepo, providerRepo, CLOCK);
    final ServiceLineUseCase lineUc =
            new ServiceLineUseCase(lineRepo, activityRepo, providerRepo, packageRepo, CLOCK);
}
