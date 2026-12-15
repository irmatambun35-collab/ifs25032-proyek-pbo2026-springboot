package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.Role;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {
    private final Fixture f = new Fixture();

    @Test
    void registerHashesPasswordWithBcrypt() throws Exception {
        User u = f.auth.register("  budi ", "rahasia123", " Budi ");
        assertTrue(u.id() > 0);
        assertEquals("budi", u.username());
        assertEquals("Budi", u.fullName());
        assertEquals(Role.USER, u.role());
        assertNotEquals("rahasia123", u.passwordHash());
        assertTrue(u.passwordHash().startsWith("$2"));
    }

    @Test
    void registerValidation() throws Exception {
        assertThrows(ValidationException.class, () -> f.auth.register(null, "rahasia123", "A"));
        assertThrows(ValidationException.class, () -> f.auth.register("ab", "rahasia123", "A"));
        assertThrows(ValidationException.class, () -> f.auth.register("bad name", "rahasia123", "A"));
        assertThrows(ValidationException.class, () -> f.auth.register("budi", "rahasia123", null));
        assertThrows(ValidationException.class, () -> f.auth.register("budi", "rahasia123", "  "));
        assertThrows(ValidationException.class, () -> f.auth.register("budi", null, "A"));
        assertThrows(ValidationException.class, () -> f.auth.register("budi", "1234567", "A"));
        f.auth.register("budi", "12345678", "Budi");
        assertThrows(ValidationException.class, () -> f.auth.register("BUDI", "12345678", "Budi"));
    }

    @Test
    void loginFlow() throws Exception {
        f.auth.register("budi", "rahasia123", "Budi");
        assertEquals("budi", f.auth.login(" budi ", "rahasia123").username());
        assertThrows(ValidationException.class, () -> f.auth.login(null, "rahasia123"));
        assertThrows(ValidationException.class, () -> f.auth.login("  ", "rahasia123"));
        assertThrows(ValidationException.class, () -> f.auth.login("budi", null));
        assertThrows(ValidationException.class, () -> f.auth.login("budi", ""));
        assertThrows(ValidationException.class, () -> f.auth.login("tidakada", "rahasia123"));
        assertThrows(ValidationException.class, () -> f.auth.login("budi", "salahsalah"));
    }

    @Test
    void ensureRootAdminCreatesAndIsIdempotent() throws Exception {
        User first = f.auth.ensureRootAdmin("admin", "admin12345");
        assertEquals(Role.ADMIN, first.role());
        User second = f.auth.ensureRootAdmin("admin", "admin12345");
        assertEquals(first.id(), second.id());
        assertEquals(first.passwordHash(), second.passwordHash());
        assertEquals(1, f.userRepo.findAll().size());
    }

    @Test
    void ensureRootAdminResetsChangedPassword() throws Exception {
        User first = f.auth.ensureRootAdmin("admin", "passwordlama");
        User second = f.auth.ensureRootAdmin("admin", "admin12345");
        assertEquals(first.id(), second.id());
        assertEquals(1, f.userRepo.findAll().size());
        assertEquals(Role.ADMIN, f.auth.login("admin", "admin12345").role());
        assertThrows(ValidationException.class, () -> f.auth.login("admin", "passwordlama"));
    }

    @Test
    void ensureRootAdminPromotesRegularUser() throws Exception {
        f.auth.register("admin", "admin12345", "Orang Biasa");
        User root = f.auth.ensureRootAdmin("admin", "admin12345");
        assertEquals(Role.ADMIN, root.role());
        assertEquals("Orang Biasa", root.fullName());
        assertEquals(1, f.userRepo.findAll().size());
    }
}