package org.delcom.ifs25032springboottelvora.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.adapter.repository.*;
import org.delcom.ifs25032springboottelvora.domain.entity.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Repository JDBC diuji pada H2 in-memory (MODE=PostgreSQL). */
class JdbcRepositoriesTest {
    private static final AtomicInteger SEQ = new AtomicInteger();
    private static final LocalDateTime T1 = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final LocalDateTime T2 = LocalDateTime.of(2026, 12, 2, 10, 0);
    private static DataSource ds;
    private static JdbcUserRepository users;
    private static JdbcProviderRepository providers;
    private static JdbcDataPackageRepository packages;
    private static JdbcServiceLineRepository lines;
    private static JdbcServiceActivityRepository activities;

    @BeforeAll
    static void init() {
        ds = new DriverManagerDataSource("jdbc:h2:mem:telvora_jdbc;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds); // idempoten
        users = new JdbcUserRepository(ds);
        providers = new JdbcProviderRepository(ds);
        packages = new JdbcDataPackageRepository(ds);
        lines = new JdbcServiceLineRepository(ds);
        activities = new JdbcServiceActivityRepository(ds);
    }

    private static User newUser() {
        return users.save(new User(0, "user" + SEQ.incrementAndGet(), "hash", "Nama", Role.USER, null));
    }

    private static Provider newProvider() {
        return providers.save(new Provider(0, "Provider" + SEQ.incrementAndGet(), "PRV", null));
    }

    private static ServiceLine newLine(User u, Provider p, LocalDateTime at) {
        return lines.save(new ServiceLine(0, u.id(), p.id(), "0812" + SEQ.incrementAndGet(), "Layanan", 1000, 2048,
                1024, LocalDate.of(2027, 1, 15), null, at));
    }

    @Test
    void userRepository() {
        User u = newUser();
        assertTrue(u.id() > 0);
        assertEquals(u, users.findById(u.id()).orElseThrow());
        assertEquals(u.id(), users.findByUsername(u.username().toUpperCase()).orElseThrow().id());
        assertTrue(users.findByUsername("tidak-ada").isEmpty());
        User updated = users.save(u.withFullName("Baru").withPhotoPath("f.png").withPasswordHash("h2"));
        assertEquals("Baru", users.findById(u.id()).orElseThrow().fullName());
        assertEquals("f.png", updated.photoPath());
        assertTrue(users.findAll().stream().anyMatch(x -> x.id() == u.id()));
        assertTrue(users.deleteById(u.id()));
        assertFalse(users.deleteById(u.id()));
        assertTrue(users.findById(u.id()).isEmpty());
    }

    @Test
    void providerRepository() {
        Provider p = newProvider();
        assertEquals(p, providers.findById(p.id()).orElseThrow());
        assertEquals(p.id(), providers.findByName(p.name().toLowerCase()).orElseThrow().id());
        assertTrue(providers.findByName("tidak-ada").isEmpty());
        providers.save(new Provider(p.id(), p.name(), "NEW", "188"));
        assertEquals("188", providers.findById(p.id()).orElseThrow().hotline());
        assertTrue(providers.findAll().stream().anyMatch(x -> x.id() == p.id()));
        assertTrue(providers.deleteById(p.id()));
        assertFalse(providers.deleteById(p.id()));
    }

    @Test
    void dataPackageRepository() {
        Provider p = newProvider();
        DataPackage a = packages.save(new DataPackage(0, p.id(), "A", 1024, 7, 5000, T1));
        DataPackage b = packages.save(new DataPackage(0, p.id(), "B", 2048, 30, 0, T2));
        assertEquals(a, packages.findById(a.id()).orElseThrow());
        assertEquals(List.of(b.id(), a.id()), packages.findByProviderId(p.id()).stream().map(DataPackage::id).toList());
        packages.save(new DataPackage(a.id(), p.id(), "A2", 4096, 14, 9000, T2));
        assertEquals("A2", packages.findById(a.id()).orElseThrow().name());
        assertTrue(packages.findAll().size() >= 2);
        assertTrue(packages.deleteById(a.id()));
        assertFalse(packages.deleteById(a.id()));
        assertTrue(packages.findById(a.id()).isEmpty());
    }

    @Test
    void serviceLineRepository() {
        User u = newUser();
        Provider p = newProvider();
        ServiceLine old = newLine(u, p, T1);
        ServiceLine recent = newLine(u, p, T2);
        assertEquals(old, lines.findById(old.id()).orElseThrow());
        assertEquals(List.of(recent.id(), old.id()), lines.findByUserId(u.id()).stream().map(ServiceLine::id).toList());
        ServiceLine changed = old.adjusted(5, 10, 3, LocalDate.of(2027, 2, 1), T2);
        lines.save(changed);
        assertEquals(changed, lines.findById(old.id()).orElseThrow());
        assertTrue(lines.findAll().size() >= 2);
        assertTrue(lines.deleteById(old.id()));
        assertFalse(lines.deleteById(old.id()));
        assertTrue(lines.findById(old.id()).isEmpty());
    }

    @Test
    void serviceActivityRepository() {
        User u = newUser();
        Provider p = newProvider();
        ServiceLine l = newLine(u, p, T1);
        ServiceActivity a1 = activities.save(new ServiceActivity(0, l.id(), u.id(), ActivityType.PULSA_IN, 100, "n", "b.png", T1));
        ServiceActivity a2 = activities.save(new ServiceActivity(0, l.id(), u.id(), ActivityType.QUOTA_OUT, 50, null, null, T2));
        assertEquals(a1, activities.findById(a1.id()).orElseThrow());
        assertEquals(List.of(a2.id(), a1.id()), activities.findByUserId(u.id()).stream().map(ServiceActivity::id).toList());
        activities.save(new ServiceActivity(a1.id(), l.id(), u.id(), ActivityType.PULSA_OUT, 7, "x", null, T1));
        assertEquals(ActivityType.PULSA_OUT, activities.findById(a1.id()).orElseThrow().type());
        assertTrue(activities.findAll().size() >= 2);
        assertTrue(activities.deleteById(a1.id()));
        assertFalse(activities.deleteById(a1.id()));
        activities.deleteByServiceLineId(l.id());
        assertTrue(activities.findByUserId(u.id()).isEmpty());
    }
}
