package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class UserUseCaseTest {
    private final Fixture f = new Fixture();

    @Test
    void listAndGet() throws Exception {
        User u = f.auth.register("budi", "rahasia123", "Budi");
        assertEquals(1, f.userUc.listUsers().size());
        assertEquals("budi", f.userUc.getUser(u.id()).username());
        assertThrows(EntityNotFoundException.class, () -> f.userUc.getUser(99));
    }

    @Test
    void updateProfile() throws Exception {
        User u = f.auth.register("budi", "rahasia123", "Budi");
        String oldHash = u.passwordHash();
        assertThrows(EntityNotFoundException.class, () -> f.userUc.updateProfile(99, "X", null));
        assertThrows(ValidationException.class, () -> f.userUc.updateProfile(u.id(), null, null));
        assertThrows(ValidationException.class, () -> f.userUc.updateProfile(u.id(), "  ", null));
        assertThrows(ValidationException.class, () -> f.userUc.updateProfile(u.id(), "Budi", "1234567"));

        assertEquals(oldHash, f.userUc.updateProfile(u.id(), " Budi S ", null).passwordHash());
        assertEquals("Budi S", f.userUc.getUser(u.id()).fullName());
        assertEquals(oldHash, f.userUc.updateProfile(u.id(), "Budi S", "").passwordHash());

        User changed = f.userUc.updateProfile(u.id(), "Budi S", "passwordbaru");
        assertNotEquals(oldHash, changed.passwordHash());
        assertEquals("budi", f.auth.login("budi", "passwordbaru").username());
    }

    @Test
    void updatePhoto() throws Exception {
        User u = f.auth.register("budi", "rahasia123", "Budi");
        assertEquals("foto.png", f.userUc.updatePhoto(u.id(), "foto.png").photoPath());
        assertThrows(EntityNotFoundException.class, () -> f.userUc.updatePhoto(99, "x.png"));
    }
}
