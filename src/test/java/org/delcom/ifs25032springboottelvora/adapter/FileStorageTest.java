package org.delcom.ifs25032springboottelvora.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileStorageTest {
    @TempDir Path tmp;

    @Test
    void savesValidImage() throws Exception {
        FileStorage s = new FileStorage(tmp.resolve("up").toString());
        String name = s.save("Foto.PNG", new byte[]{1, 2, 3});
        assertTrue(name.endsWith(".png"));
        assertTrue(Files.exists(s.root().resolve(name)));
        assertEquals(tmp.resolve("up").toAbsolutePath().normalize(), s.root());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        FileStorage s = new FileStorage(tmp.toString());
        byte[] ok = {1};
        assertThrows(ValidationException.class, () -> s.save("x.exe", ok));
        assertThrows(ValidationException.class, () -> s.save(null, ok));
        assertThrows(ValidationException.class, () -> s.save("noext", ok));
        assertThrows(ValidationException.class, () -> s.save("a.png", null));
        assertThrows(ValidationException.class, () -> s.save("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> s.save("a.png", new byte[5 * 1024 * 1024 + 1]));
    }

    @Test
    void writeFailureBecomesDomainException() throws Exception {
        Path dir = tmp.resolve("gone");
        FileStorage s = new FileStorage(dir.toString());
        Files.delete(dir);
        DomainException e = assertThrows(DomainException.class, () -> s.save("a.png", new byte[]{1}));
        assertEquals(DomainException.class, e.getClass());
    }

    @Test
    void constructorFailureIsReported() throws Exception {
        Path file = Files.createFile(tmp.resolve("blocker"));
        assertThrows(IllegalStateException.class, () -> new FileStorage(file.resolve("sub").toString()));
    }
}
